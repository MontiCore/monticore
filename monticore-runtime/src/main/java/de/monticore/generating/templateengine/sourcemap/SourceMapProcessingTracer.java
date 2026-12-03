/* (c) https://github.com/MontiCore/monticore */

package de.monticore.generating.templateengine.sourcemap;

import de.monticore.ast.ASTNode;
import de.monticore.generating.templateengine.TemplateController;
import freemarker.core.Environment;
import freemarker.core.TemplateProcessingTracer;
import freemarker.core.TextBlock;
import freemarker.template.AdapterTemplateModel;
import freemarker.template.Template;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import freemarker.template.utility.DeepUnwrap;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Hook to monitor the elements of the template and create the source-map for the template.
 */
public class SourceMapProcessingTracer implements TemplateProcessingTracer {

  private static final AtomicInteger NEXT_ELEMENT_ID = new AtomicInteger(0);

  protected static final TracedNodeInfo SKIP = new TracedNodeInfo(-1, false, 0, 0, 0, 0);

  private final SourceMapCalculator calculator;
  private final Template rootTemplate;
  private final TemplateTraceMetadata rootMetadata;
  private final Function<Template, TemplateTraceMetadata> metadataProvider;

  public SourceMapProcessingTracer(
      SourceMapCalculator calculator,
      Template rootTemplate,
      Function<Template, TemplateTraceMetadata> metadataProvider) {
    this.calculator = calculator;
    this.rootTemplate = rootTemplate;
    this.metadataProvider = metadataProvider;
    this.rootMetadata = metadataProvider.apply(rootTemplate);
  }

  @Override
  public void enterElement(Environment env, TracedElement element) {
    TemplateTraceMetadata metadata = resolveMetadata(element);
    TracedNodeInfo info = metadata.getOrClassify(element);
    if (info == SKIP) {
      return;
    }
    ASTNode astNode = info.isDollarVariable() ? extractAst(env) : null;
    calculator.report(info.elementId(), info.beginLine(), info.beginCol(), metadata.getTemplateSource(), astNode, true, env.getOut());
  }

  @Override
  public void exitElement(Environment env, TracedElement element) {
    TemplateTraceMetadata metadata = resolveMetadata(element);
    TracedNodeInfo info = metadata.getOrClassify(element);
    if (info == SKIP) {
      return;
    }
    ASTNode astNode = info.isDollarVariable() ? extractAst(env) : null;
    calculator.report(info.elementId(), info.endLine(), info.endCol(), metadata.getTemplateSource(), astNode, false, env.getOut());
  }

  private TemplateTraceMetadata resolveMetadata(TracedElement element) {
    Template elemTemplate = element.getTemplate();
    if (elemTemplate == null || elemTemplate == rootTemplate) {
      return rootMetadata;
    }
    return metadataProvider.apply(elemTemplate);
  }

  private ASTNode extractAst(Environment env) {
    try {
      TemplateModel model = env.getVariable(TemplateController.AST);
      // Check by hand for AdapterTemplateModel (hot-path), fallback to generic DeepUnwrap
      if (model instanceof AdapterTemplateModel adapter) {
        Object adapted = adapter.getAdaptedObject(ASTNode.class);
        if (adapted instanceof ASTNode node) {
          return node;
        }
      }
      if (model != null) {
        Object unwrapped = DeepUnwrap.unwrap(model);
        if (unwrapped instanceof ASTNode node) {
          return node;
        }
      }
    } catch (TemplateModelException ignored) {
      // No AST node bound in current scope
    }
    return null;
  }

  /**
   * Cached classification and 0-based source coordinates for a single AST element.
   */
  public record TracedNodeInfo(
      int elementId,
      boolean isDollarVariable,
      int beginLine,
      int beginCol,
      int endLine,
      int endCol) {}


  /**
   * Tracing metadata that contains encountered nodes with their classification.
   */
  public static class TemplateTraceMetadata {
    protected final String templateSource;
    protected final Map<TracedElement, TracedNodeInfo> nodeCache = new IdentityHashMap<>();

    public TemplateTraceMetadata(String templateSource) {
      this.templateSource = templateSource;
    }

    public String getTemplateSource() {
      return templateSource;
    }

    public TracedNodeInfo getOrClassify(TracedElement element) {
      TracedNodeInfo info = nodeCache.get(element);
      if (info != null) {
        return info;
      }
      info = classify(element);
      nodeCache.put(element, info);
      return info;
    }

    protected static TracedNodeInfo classify(TracedElement element) {
      // DollarVariable is package-private, thus check via class-name
      if (element.getClass().getName().contains("DollarVariable")) {
        return createInfo(element, true);
      }
      if (element instanceof TextBlock tb && !tb.getCanonicalForm().isBlank()) {
        return createInfo(element, false);
      }
      // For now, only DollarVariables and TextBlock is interesting, as they produce output
      return SKIP;
    }

    protected static TracedNodeInfo createInfo(TracedElement element, boolean isDollarVariable) {
      int beginLine = normalizePosition(element.getBeginLine()) - 1;
      int beginCol = normalizePosition(element.getBeginColumn()) - 1;
      int endLine = normalizePosition(element.getEndLine()) - 1;
      int endCol = normalizePosition(element.getEndColumn()) - 1;
      return new TracedNodeInfo(NEXT_ELEMENT_ID.getAndIncrement(), isDollarVariable, beginLine, beginCol, endLine, endCol);
    }

    private static int normalizePosition(int pos) {
      return Math.max(pos, 1);
    }
  }
}
