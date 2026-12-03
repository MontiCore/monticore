/* (c) https://github.com/MontiCore/monticore */

package de.monticore.generating.templateengine.freemarker;

import static com.google.common.base.Strings.isNullOrEmpty;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.WeakHashMap;

import de.monticore.generating.templateengine.reporting.Reporting;
import de.monticore.generating.templateengine.sourcemap.SourceMapCalculator;
import de.monticore.generating.templateengine.sourcemap.SourceMapProcessingTracer;
import de.se_rwth.commons.logging.Log;
import com.google.common.base.Preconditions;
import freemarker.core.Environment;
import freemarker.log.Logger;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;

/**
 * Helps to process FreeMarker templates with MontiCore.
 *
 *
 */
public class FreeMarkerTemplateEngine {

  public static final String FM_FILE_EXTENSION = ".ftl";
  protected final Configuration configuration;
  // Use WeakHashmap to ensure the tracing metadata are automatically removed when the template is
  // evicted by FreeMarker in its cache.
  protected final Map<Template, SourceMapProcessingTracer.TemplateTraceMetadata> traceMetadataCache = new WeakHashMap<>();

  public FreeMarkerTemplateEngine(Configuration configuration) {
    this.configuration = Preconditions.checkNotNull(
            configuration,
            "0xA4048 Configuration must not be null in FreeMarkerTemplateEngine constructor.");
  }

  /**
   * Loads the template named qualifiedTemplateName from the class path.
   *
   * @param qualifiedTemplateName full qualified template name EXCLUDING the
   *          file extension
   * @return the FreeMarker template or null, if the template is not available
   */
  public Template loadTemplate(String qualifiedTemplateName) {
    isNullOrEmpty(qualifiedTemplateName);

    // use empty logger to suppress default free marker log behaviour
    System.setProperty(Logger.SYSTEM_PROPERTY_NAME_LOGGER_LIBRARY, Logger.LIBRARY_NAME_NONE);

    Template result;
    try {
      result = configuration.getTemplate(qualifiedTemplateName);
    }
    catch (IOException e) {
      throw new MontiCoreFreeMarkerException("0xA0560 Unable to load template: " + e.getMessage());
    }
    return result;
  }

  /**
   * Gets the tracing metadata for the template or creates a new one if this is the first encounter
   * for this template.
   *
   * @param template The template to get or create the tracing metadata for.
   * @return The tracing metadata for this template.
   */
  protected SourceMapProcessingTracer.TemplateTraceMetadata getOrCreateTraceMetadata(Template template) {
    SourceMapProcessingTracer.TemplateTraceMetadata metadata = traceMetadataCache.get(template);
    if (metadata == null) {
      String templateSource = resolveTemplateSource(template);
      metadata = new SourceMapProcessingTracer.TemplateTraceMetadata(templateSource);
      traceMetadataCache.put(template, metadata);
    }
    return metadata;
  }

  /**
   * Resolves the source of the template.
   * @return The source of the template.
   */
  protected String resolveTemplateSource(Template template) {
    String templateSource = template.getName();
    try {
      Object src = configuration.getTemplateLoader().findTemplateSource(template.getName());
      if (src != null) {
        templateSource = src.toString().replace('\\', '/');
      }
    } catch (IOException e) {
      Log.warn("0xA0559 Could not find fully qualified source URL of Template.");
    }
    return templateSource;
  }

  /**
   * Runs the Template engine on the given template and data and writes the
   * result into the StringBuilder buffer
   *
   * @param buffer contains the result
   * @param data data for the template
   * @param template the template file
   */
  public void run(StringBuilder buffer, Object data, Template template) {
    Preconditions.checkNotNull(template, "0xA0562 The given template must not be null");
    String seperator = System.getProperty("line.seperator");

    ContentWriter w;
    try {
      if (Reporting.isTemplateSourceMappingEnabled() && !Reporting.isConfigTemplate(template.getName())) {
        PositionTrackingContentWriter trackingWriter = new PositionTrackingContentWriter(buffer);
        w = trackingWriter;
        SourceMapCalculator calculator = new SourceMapCalculator(trackingWriter, template);
        Environment env = template.createProcessingEnvironment(data, w);
        env.setTemplateProcessingTracer(
            new SourceMapProcessingTracer(calculator, template, this::getOrCreateTraceMetadata));
        env.process();
      } else {
        w = new ContentWriter(buffer);
        template.process(data, w);
      }
      w.flush();
    }
    catch (TemplateException e) {
      StringBuilder causedExceptionInfo = new StringBuilder();
      if (e.getCause() instanceof MontiCoreFreeMarkerException) {
        throw (MontiCoreFreeMarkerException)e.getCause();
      }

      Throwable targetException;
      if (e.getCause() instanceof InvocationTargetException) {
        targetException =  ((InvocationTargetException)e.getCause()).getTargetException();
        if (targetException != null) {
          causedExceptionInfo.append("\n").append(targetException);
        }
      }
      MontiCoreFreeMarkerException mcFtlException = new MontiCoreFreeMarkerException("0xA0561 Unable to execute template " + template.getName() + " : " +
              e.getLocalizedMessage() +
              seperator + "Exception-type: " + e.getCause() + causedExceptionInfo +
              seperator + "Caused by " + seperator + e.getFTLInstructionStack(),
          e.getCause());
      if (e.getCause() instanceof Error) {
        // In case an error is thrown (such as MCFatalErrors), we omit setting
        // the FTL context and instead pass the error directly along (to make errors readable)

        // The MontiCoreFreeMarkerException/ftl context is added to the
        // stacktrace as a suppressed exception
        // (but does not modify the error message)
        e.getCause().addSuppressed(mcFtlException);
        throw (Error) e.getCause();
      }
      throw mcFtlException;
    }
    catch (IOException e) {
      throw new MontiCoreFreeMarkerException("0xA0563 Could not read template " + template.getName() + " : " + e.getLocalizedMessage() +
              seperator + "Exception-type: " + e.getCause())  ;
    }
  }

  /**
   * Loads the template first using the loadTemplate() method then runs the
   * template engine using the run() method.
   *
   * @param qualifiedTemplateName full qualified template name EXCLUDING the
   *          file extension
   * @param buffer contains the result
   * @param data data for the template
   */
  public void loadAndRun(String qualifiedTemplateName, StringBuilder buffer, Object data) {
    Template t = loadTemplate(qualifiedTemplateName);
    run(buffer, data, t);
  }

  public static class ContentWriter extends Writer {

    StringBuilder buffer;

    public ContentWriter(StringBuilder buffer) {
      this.buffer = buffer;
    }

    public void write(char[] cbuf, int off, int len) {
      buffer.append(cbuf, off, len);
    }
    public void flush() { }
    public void close() { }

    public String getCurrentContent() {
      return buffer.toString();
    }
  }

  /**
   * {@link ContentWriter} specialization used only when source map generation is enabled.
   * Tracks line count and column offset incrementally in O(1) per written character so
   * {@link SourceMapCalculator} does not need to copy and re-scan the accumulated buffer.
   */
  public static class PositionTrackingContentWriter extends ContentWriter {

    private int lineCount = 0;
    private int currentColumn = 0;
    private boolean lastCharWasCR = false;

    public PositionTrackingContentWriter(StringBuilder buffer) {
      super(buffer);
      int initialLen = buffer.length();
      for (int i = 0; i < initialLen; i++) {
        updatePosition(buffer.charAt(i));
      }
    }

    @Override
    public void write(char[] cbuf, int off, int len) {
      super.write(cbuf, off, len);
      int end = off + len;
      for (int i = off; i < end; i++) {
        updatePosition(cbuf[i]);
      }
    }

    private void updatePosition(char c) {
      if (c == '\n') {
        if (!lastCharWasCR) {
          lineCount++;
          currentColumn = 0;
        }
        lastCharWasCR = false;
      } else if (c == '\r') {
        lineCount++;
        currentColumn = 0;
        lastCharWasCR = true;
      } else {
        currentColumn++;
        lastCharWasCR = false;
      }
    }

    public int getLineCount() {
      return lineCount;
    }

    public int getCurrentColumn() {
      return currentColumn;
    }

    public int getCurrentLength() {
      return buffer.length();
    }

    public char charAt(int index) {
      return buffer.charAt(index);
    }
  }
}
