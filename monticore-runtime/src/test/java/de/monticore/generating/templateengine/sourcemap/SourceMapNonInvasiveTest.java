/* (c) https://github.com/MontiCore/monticore */

package de.monticore.generating.templateengine.sourcemap;

import de.monticore.ast.ASTNodeMock;
import de.monticore.generating.GeneratorEngine;
import de.monticore.generating.GeneratorSetup;
import de.monticore.generating.templateengine.TemplateController;
import de.monticore.generating.templateengine.freemarker.FreeMarkerTemplateEngine;
import de.monticore.generating.templateengine.reporting.Reporting;
import de.monticore.generating.templateengine.reporting.commons.ReportManager;
import de.monticore.generating.templateengine.reporting.reporter.TemplateSourceMappingReporter;
import de.monticore.runtime.junit.AbstractMCTest;
import de.monticore.runtime.junit.MCAssertions;
import freemarker.cache.StringTemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.DefaultObjectWrapperBuilder;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies that enabling template source mapping is non-invasive:
 * generated output with source mapping enabled must be byte-for-byte identical
 * to generated output with source mapping disabled.
 */
public class SourceMapNonInvasiveTest extends AbstractMCTest {

  private static final String REPORT_DIR = "target/sourcemap-noninvasive-test";

  @AfterEach
  public void tearDownReporting() {
    Reporting.off();
    Reporting.clearReportHooks();
    SourceMapCalculator.reset();
  }

  private void enableSourceMapping() {
    SourceMapCalculator.reset();
    ReportManager.ReportManagerFactory factory = modelName -> {
      ReportManager reports = new ReportManager(REPORT_DIR);
      reports.addReportEventHandler(new TemplateSourceMappingReporter(REPORT_DIR, false));
      return reports;
    };
    Reporting.init(REPORT_DIR, factory);
    Reporting.on("NonInvasiveTestModel");
  }

  private void disableSourceMapping() {
    Reporting.off();
    Reporting.clearReportHooks();
    SourceMapCalculator.reset();
  }

  private String runInlineTemplate(String name, String templateSource, SimpleHash data, boolean enableSourceMap) {
    GeneratorSetup setup = new GeneratorSetup();
    Configuration config = setup.getConfig();
    StringTemplateLoader loader = new StringTemplateLoader();
    loader.putTemplate(name, templateSource);
    config.setTemplateLoader(loader);

    if (enableSourceMap) {
      enableSourceMapping();
    } else {
      disableSourceMapping();
    }

    try {
      FreeMarkerTemplateEngine engine = new FreeMarkerTemplateEngine(config);
      Template template = engine.loadTemplate(name);

      StringBuilder buffer = new StringBuilder();
      if (enableSourceMap) {
        SourceMapCalculator.pushTemplate(template);
      }
      engine.run(buffer, data, template);
      if (enableSourceMap) {
        SourceMapCalculator.popTemplate(template);
      }
      return buffer.toString();
    } finally {
      disableSourceMapping();
    }
  }

  private void assertInlineNonInvasive(String name, String templateSource, SimpleHash data) {
    String expected = runInlineTemplate(name, templateSource, data, false);
    String actual = runInlineTemplate(name, templateSource, data, true);
    assertEquals(expected, actual, "Source mapping altered generated output for template: " + name);
    MCAssertions.assertNoFindings();
  }

  private SimpleHash newData() {
    SimpleHash data = new SimpleHash(new DefaultObjectWrapperBuilder(GeneratorSetup.FREEMARKER_VERSION).build());
    data.put(TemplateController.AST, ASTNodeMock.INSTANCE);
    return data;
  }

  @Test
  public void testIndentedDirectivesAndNestedBlocks() {
    String template = ""
        + "<#-- header comment -->\n"
        + "public class Demo {\n"
        + "  <#if includeField>\n"
        + "    private int x = ${val};\n"
        + "    <#if nested>\n"
        + "      // nested comment\n"
        + "    <#else>\n"
        + "      // else branch\n"
        + "    </#if>\n"
        + "  </#if>\n"
        + "  <#list items as item>\n"
        + "    <#assign upper = item?upper_case>\n"
        + "    // item: ${upper}\n"
        + "  </#list>\n"
        + "}\n";

    SimpleHash data = newData();
    data.put("includeField", true);
    data.put("nested", true);
    data.put("val", 42);
    data.put("items", java.util.List.of("a", "b"));

    assertInlineNonInvasive("IndentedDirectives", template, data);
  }

  @Test
  public void testWhitespaceControlDirectives() {
    String template = ""
        + "  <#lt>trimmedLeft\n"
        + "trimmedRight<#rt>   \n"
        + "   <#t>trimmedBoth   \n"
        + "end\n";

    assertInlineNonInvasive("WhitespaceControl", template, newData());
  }

  @Test
  public void testTabIndentedTemplate() {
    String template = ""
        + "public class Tabs {\n"
        + "\t<#if show>\n"
        + "\t\tprivate String name = \"${name}\";\n"
        + "\t</#if>\n"
        + "\tpublic void run() {\n"
        + "\t\tSystem.out.println(\"${name}\");\n"
        + "\t}\n"
        + "}\n";

    SimpleHash data = newData();
    data.put("show", true);
    data.put("name", "tabTest");

    assertInlineNonInvasive("TabIndented", template, data);
  }

  @Test
  public void testCrlfLineEndingsAndTrailingNewline() {
    String template = ""
        + "<#-- CRLF template -->\r\n"
        + "<#if active>\r\n"
        + "  line1 ${v}\r\n"
        + "  <#if inner>\r\n"
        + "    line2\r\n"
        + "  </#if>\r\n"
        + "</#if>\r\n"
        + "}\r\n";

    SimpleHash data = newData();
    data.put("active", true);
    data.put("inner", true);
    data.put("v", "ok");

    assertInlineNonInvasive("CrlfTemplate", template, data);
  }

  @Test
  public void testCd2JavaEnumPattern() {
    String template = ""
        + "<#-- (c) https://github.com/MontiCore/monticore -->\r\n"
        + "public enum EnumTestEnum\r\n"
        + "{\r\n"
        + "\r\n"
        + "<#list constants as enumConst>\r\n"
        + "    ${enumConst}\r\n"
        + "    <#if hasArgs??>\r\n"
        + "        <#if hasArgs>\r\n"
        + "            <#t>(\r\n"
        + "            <#t>)\r\n"
        + "        </#if>\r\n"
        + "    </#if>\r\n"
        + "    <#if !enumConst?is_last><#t>,</#if>\r\n"
        + "</#list>\r\n"
        + ";\r\n"
        + "}\r\n";

    SimpleHash data = newData();
    data.put("constants", java.util.List.of("A", "B", "C"));
    data.put("hasArgs", false);

    assertInlineNonInvasive("Cd2JavaEnumPattern", template, data);
  }

  @Test
  public void testCompressTemplatesNonInvasive() {
    SimpleHash data = newData();
    data.put("modifier", "public");
    data.put("hasTypeParams", false);
    data.put("typeParams", "");
    data.put("returnType", "void");
    data.put("name", "myMethod");
    data.put("params", "int x");
    data.put("hasThrows", false);
    data.put("throwsDecl", "");
    data.put("isAbstract", false);

    assertResourceTemplateNonInvasive("de.monticore.generating.templates.CompressMethod", data);

    data.put("hasTypeParams", true);
    data.put("typeParams", "<T>");
    data.put("hasThrows", true);
    data.put("throwsDecl", "throws IOException");
    data.put("isAbstract", true);
    assertResourceTemplateNonInvasive("de.monticore.generating.templates.CompressMethod", data);

    SimpleHash multiData = newData();
    multiData.put("first", "alpha");
    multiData.put("second", "beta");
    multiData.put("third", "gamma");
    assertResourceTemplateNonInvasive("de.monticore.generating.templates.CompressMultiLine", multiData);
  }

  @Test
  public void testBenchmarkTemplatesNonInvasive() throws IOException {
    assertGeneratorEngineNonInvasive("templateEnginePerformance.Interpolations", "TestClass", 5);
    assertGeneratorEngineNonInvasive("templateEnginePerformance.Includes", "TestClass", 5);
    assertGeneratorEngineNonInvasive("templateEnginePerformance.Compress", "TestClass", 5);
    assertGeneratorEngineNonInvasive("templateEnginePerformance.Realistic", "TestClass", 5);
  }

  private void assertResourceTemplateNonInvasive(String qualifiedTemplateName, SimpleHash data) {
    String withoutMap = runResourceTemplate(qualifiedTemplateName, data, false);
    String withMap = runResourceTemplate(qualifiedTemplateName, data, true);
    assertEquals(withoutMap, withMap, "Source mapping altered output for " + qualifiedTemplateName);
    MCAssertions.assertNoFindings();
  }

  private String runResourceTemplate(String qualifiedTemplateName, SimpleHash data, boolean enableSourceMap) {
    GeneratorSetup setup = new GeneratorSetup();
    FreeMarkerTemplateEngine engine = new FreeMarkerTemplateEngine(setup.getConfig());

    if (enableSourceMap) {
      enableSourceMapping();
    } else {
      disableSourceMapping();
    }

    try {
      Template template = engine.loadTemplate(qualifiedTemplateName);
      StringBuilder buffer = new StringBuilder();
      if (enableSourceMap) {
        SourceMapCalculator.pushTemplate(template);
      }
      engine.run(buffer, data, template);
      if (enableSourceMap) {
        SourceMapCalculator.popTemplate(template);
      }
      return buffer.toString();
    } finally {
      disableSourceMapping();
    }
  }

  private void assertGeneratorEngineNonInvasive(String templateName, Object... templateArgs) throws IOException {
    File outDir = new File(REPORT_DIR);
    outDir.mkdirs();
    Path fileOff = Path.of("Off.java");
    Path fileOn = Path.of("On.java");

    GeneratorSetup setupOff = new GeneratorSetup();
    setupOff.setOutputDirectory(outDir);
    setupOff.setTracing(false);
    disableSourceMapping();
    new GeneratorEngine(setupOff).generate(templateName, fileOff, ASTNodeMock.INSTANCE, templateArgs);

    GeneratorSetup setupOn = new GeneratorSetup();
    setupOn.setOutputDirectory(outDir);
    setupOn.setTracing(false);
    enableSourceMapping();
    try {
      new GeneratorEngine(setupOn).generate(templateName, fileOn, ASTNodeMock.INSTANCE, templateArgs);
    } finally {
      disableSourceMapping();
    }

    String expected = Files.readString(outDir.toPath().resolve(fileOff));
    String actual = Files.readString(outDir.toPath().resolve(fileOn));
    assertEquals(expected, actual, "Source mapping altered GeneratorEngine output for " + templateName);
    MCAssertions.assertNoFindings();
  }
}
