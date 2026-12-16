/* (c) https://github.com/MontiCore/monticore */
package automata;

import com.google.common.io.Resources;

import de.monticore.generating.templateengine.reporting.Reporting;
import de.monticore.generating.templateengine.reporting.commons.ReportManager;
import de.monticore.generating.templateengine.reporting.reporter.TemplateSourceMappingReporter;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.sourcemap.DecodedMapping;
import de.monticore.sourcemap.DecodedSource;
import de.monticore.sourcemap.DecodedSourceMap;
import de.monticore.sourcemap.SourceMapDecoding;
import de.se_rwth.commons.logging.Log;
import de.se_rwth.commons.logging.LogStub;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class GeneratorTest {

  protected static final String SOURCE_MAP_TARGET = "target/statepattern-sourcemap";

  @BeforeEach
  public void init(){
    LogStub.init();         // replace log by a sideffect free variant
    // LogStub.initPlusLog();  // for manual testing purpose only
    Log.enableFailQuick(false);
  }

  @BeforeEach
  public void clearFindings(){
    Log.getFindings().clear();
  }

  @BeforeEach
  public void cleanSourceMapTargetDirectory() throws IOException {
    File target = new File(SOURCE_MAP_TARGET);
    if(target.exists()){
      FileUtils.cleanDirectory(target);
    }
  }

  /* We execute the Generator here, but do not really test it:
   * (instead we use tests against the generated classes)
   */
  @Test
  public void testPingPong(){
    TemplatesTool.main(new String[] { "src/test/resources/example/PingPong.aut", "src/product/java", "target/statepattern" });
    assertEquals(0, Log.getErrorCount());
    MCAssertions.assertNoFindings();
  }

  @Test
  public void testSimple12(){
    TemplatesTool.main(new String[] { "src/test/resources/example/Simple12.aut","src/product/java", "target/statepattern" });
    assertEquals(0, Log.getErrorCount());
    MCAssertions.assertNoFindings();
  }

  @Test
  public void testWrongArguments(){
    TemplatesTool.main(new String[] {  });
    assertEquals(1, Log.getErrorCount());
    assertEquals("0xEE631 Please specify at least 3 arguments: \n"
        + "1. automata modelfile,\n"
        + "2. handcodedPath,\n"
        + "3. output directory.\n"
        + "4. (optional) templatePath\n"
        + "5. (optional) tracing", Log.getFindings().get(0).buildMsg());
  }

  @Test
  public void testSourceMapPingPong() throws IOException {
    try {
      ReportManager.ReportManagerFactory factory = modelName -> {
        ReportManager reports = new ReportManager(SOURCE_MAP_TARGET);
        reports.addReportEventHandler(new TemplateSourceMappingReporter(SOURCE_MAP_TARGET, true));
        return reports;
      };
      Reporting.init(SOURCE_MAP_TARGET, factory);
      Reporting.on("PingPong");
      TemplatesTool.main(new String[] { "src/test/resources/example/PingPong.aut", "src/product/java", SOURCE_MAP_TARGET });
      assertEquals(0, Log.getErrorCount());
      MCAssertions.assertNoFindings();

      File mapFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java.map");
      assertTrue(mapFile.exists());
      String json = Files.readString(mapFile.toPath());
      DecodedSourceMap decoded = SourceMapDecoding.parseSourceMapJson(json, null);


      URL templateUrl = getClass().getClassLoader().getResource("AbstractState.ftl");
      String templateContent = Resources.toString(templateUrl, StandardCharsets.UTF_8);
      DecodedSource src = new DecodedSource(templateUrl, templateContent, false);

      List<DecodedMapping> mappings = getMappingsForAbstractPingPongState(src, true);

      File generatedFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java");
      DecodedSourceMap expected = new DecodedSourceMap(generatedFile.getAbsolutePath(), List.of(src), mappings);

      assertEquals(expected, decoded);

    } finally {
      Reporting.off();
    }
  }

  @Test
  public void testSourceMapPingPongWithoutTracing() throws IOException {
    try {
      ReportManager.ReportManagerFactory factory = modelName -> {
        ReportManager reports = new ReportManager(SOURCE_MAP_TARGET);
        reports.addReportEventHandler(new TemplateSourceMappingReporter(SOURCE_MAP_TARGET, true));
        return reports;
      };
      Reporting.init(SOURCE_MAP_TARGET, factory);
      Reporting.on("PingPong");
      TemplatesTool.main(new String[] { "src/test/resources/example/PingPong.aut", "src/product/java", SOURCE_MAP_TARGET, "false" });
      assertEquals(0, Log.getErrorCount());
      MCAssertions.assertNoFindings();

      File mapFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java.map");
      assertTrue(mapFile.exists());
      String json = Files.readString(mapFile.toPath());
      DecodedSourceMap decoded = SourceMapDecoding.parseSourceMapJson(json, null);


      URL templateUrl = getClass().getClassLoader().getResource("AbstractState.ftl");
      String templateContent = Resources.toString(templateUrl, StandardCharsets.UTF_8);
      DecodedSource src = new DecodedSource(templateUrl, templateContent, false);

      List<DecodedMapping> mappings = getMappingsForAbstractPingPongState(src, false);

      File generatedFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java");
      DecodedSourceMap expected = new DecodedSourceMap(generatedFile.getAbsolutePath(), List.of(src), mappings);

      assertEquals(expected, decoded);

    } finally {
      Reporting.off();
    }
  }

  @Test
  public void testSourceMapPingPongWithoutContent() throws IOException {
    try {
      ReportManager.ReportManagerFactory factory = modelName -> {
        ReportManager reports = new ReportManager(SOURCE_MAP_TARGET);
        reports.addReportEventHandler(new TemplateSourceMappingReporter(SOURCE_MAP_TARGET, false));
        return reports;
      };
      Reporting.init(SOURCE_MAP_TARGET, factory);
      Reporting.on("PingPong");
      TemplatesTool.main(new String[] { "src/test/resources/example/PingPong.aut", "src/product/java", SOURCE_MAP_TARGET, "false" });
      assertEquals(0, Log.getErrorCount());
      MCAssertions.assertNoFindings();

      File mapFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java.map");
      assertTrue(mapFile.exists());
      String json = Files.readString(mapFile.toPath());
      DecodedSourceMap decoded = SourceMapDecoding.parseSourceMapJson(json, null);


      URL templateUrl = getClass().getClassLoader().getResource("AbstractState.ftl");
      DecodedSource src = new DecodedSource(templateUrl);

      List<DecodedMapping> mappings = getMappingsForAbstractPingPongState(src, false);

      File generatedFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java");
      DecodedSourceMap expected = new DecodedSourceMap(generatedFile.getAbsolutePath(), List.of(src), mappings);

      assertEquals(expected, decoded);

    } finally {
      Reporting.off();
    }
  }

  @Test
  public void testDisabledSourceMap(){
    try {
      ReportManager.ReportManagerFactory factory = modelName -> {
        ReportManager reports = new ReportManager(SOURCE_MAP_TARGET);
        return reports;
      };
      Reporting.init(SOURCE_MAP_TARGET, factory);
      Reporting.on("PingPong");
      TemplatesTool.main(new String[] { "src/test/resources/example/PingPong.aut", "src/product/java", SOURCE_MAP_TARGET, "false" });
      assertEquals(0, Log.getErrorCount());
      MCAssertions.assertNoFindings();

      File mapFile = new File(SOURCE_MAP_TARGET + "/AbstractPingPongState.java.map");
      assertFalse(mapFile.exists());

    } finally {
      Reporting.off();
    }
  }

  private List<DecodedMapping> getMappingsForAbstractPingPongState(DecodedSource src, boolean isTracing){
    int t = isTracing ? 1 : 0;
    return List.of(
        new DecodedMapping(2 + t, 0, src, 5, 0, null),
        // Verify summary of the class
        new DecodedMapping(3 + t, 0, src, 6, 0, null),
        new DecodedMapping(4 + t, 0, src, 7, 0, null),
        new DecodedMapping(5 + t, 0, src, 8, 0, null),
        new DecodedMapping(6 + t, 0, src, 9, 0, null),
        // class definition
        new DecodedMapping(7 + t, 0, src, 10, 0, null),
        new DecodedMapping(7 + t, 22, src, 10, 22, null),
        new DecodedMapping(7 + t, 43, src, 10, 34, null),
        new DecodedMapping(8 + t, 0, src, 11, 0, null),
        // ----------------------- Start Game -----------------------
        // Summary of handleStartGame
        new DecodedMapping(9 + t, 0, src, 14, 0, null),
        new DecodedMapping(10 + t, 0, src, 15, 0, null),
        new DecodedMapping(10 + t, 24, src, 15, 24, null),
        new DecodedMapping(10 + t, 33, src, 15, 49, null),
        new DecodedMapping(11 + t, 0, src, 16, 0, null),
        new DecodedMapping(12 + t, 0, src, 17, 0, null),
        new DecodedMapping(12 + t, 12, src, 17, 12, null),
        new DecodedMapping(12 + t, 20, src, 17, 24, null),
        new DecodedMapping(13 + t, 0, src, 18, 0, null),
        // method definition
        new DecodedMapping(14 + t, 0, src, 19, 0, null),
        new DecodedMapping(14 + t, 13, src, 19, 13, null),
        new DecodedMapping(14 + t, 22, src, 19, 38, null),
        new DecodedMapping(14 + t, 23, src, 19, 39, null),
        new DecodedMapping(14 + t, 31, src, 19, 51, null),
        // method body
        new DecodedMapping(15 + t, 0, src, 20, 0, null),
        new DecodedMapping(16 + t, 0, src, 21, 0, null),
        new DecodedMapping(17 + t, 0, src, 22, 0, null),
        new DecodedMapping(18 + t, 0, src, 23, 0, null),
        // ----------------------- Stop Game -----------------------
        // Summary of handleStopGame
        new DecodedMapping(19 + t, 0, src, 14, 0, null),
        new DecodedMapping(20 + t, 0, src, 15, 0, null),
        new DecodedMapping(20 + t, 24, src, 15, 24, null),
        new DecodedMapping(20 + t, 32, src, 15, 49, null),
        new DecodedMapping(21 + t, 0, src, 16, 0, null),
        new DecodedMapping(22 + t, 0, src, 17, 0, null),
        new DecodedMapping(22 + t, 12, src, 17, 12, null),
        new DecodedMapping(22 + t, 20, src, 17, 24, null),
        new DecodedMapping(23 + t, 0, src, 18, 0, null),
        // method definition
        new DecodedMapping(24 + t, 0, src, 19, 0, null),
        new DecodedMapping(24 + t, 13, src, 19, 13, null),
        new DecodedMapping(24 + t, 21, src, 19, 38, null),
        new DecodedMapping(24 + t, 22, src, 19, 39, null),
        new DecodedMapping(24 + t, 30, src, 19, 51, null),
        // method body
        new DecodedMapping(25 + t, 0, src, 20, 0, null),
        new DecodedMapping(26 + t, 0, src, 21, 0, null),
        new DecodedMapping(27 + t, 0, src, 22, 0, null),
        new DecodedMapping(28 + t, 0, src, 23, 0, null),
        // ----------------------- Return Ball -----------------------
        // Summary of handleReturnBall
        new DecodedMapping(29 + t, 0, src, 14, 0, null),
        new DecodedMapping(30 + t, 0, src, 15, 0, null),
        new DecodedMapping(30 + t, 24, src, 15, 24, null),
        new DecodedMapping(30 + t, 34, src, 15, 49, null),
        new DecodedMapping(31 + t, 0, src, 16, 0, null),
        new DecodedMapping(32 + t, 0, src, 17, 0, null),
        new DecodedMapping(32 + t, 12, src, 17, 12, null),
        new DecodedMapping(32 + t, 20, src, 17, 24, null),
        new DecodedMapping(33 + t, 0, src, 18, 0, null),
        // method definition
        new DecodedMapping(34 + t, 0, src, 19, 0, null),
        new DecodedMapping(34 + t, 13, src, 19, 13, null),
        new DecodedMapping(34 + t, 23, src, 19, 38, null),
        new DecodedMapping(34 + t, 24, src, 19, 39, null),
        new DecodedMapping(34 + t, 32, src, 19, 51, null),
        // method body
        new DecodedMapping(35 + t, 0, src, 20, 0, null),
        new DecodedMapping(36 + t, 0, src, 21, 0, null),
        new DecodedMapping(37 + t, 0, src, 22, 0, null),
        new DecodedMapping(38 + t, 0, src, 23, 0, null),
        // closing bracket
        new DecodedMapping(39 + t, 0, src, 25, 0, null)
    );
  }
}
