/* (c) https://github.com/MontiCore/monticore */

package de.monticore.codegen.parser;

import de.monticore.MontiCoreScript;
import de.monticore.cd4code.CD4CodeMill;
import de.monticore.generating.templateengine.GlobalExtensionManagement;
import de.monticore.generating.templateengine.reporting.Reporting;
import de.monticore.grammar.MCGrammarSymbolTableHelper;
import de.monticore.grammar.grammar._ast.ASTMCGrammar;
import de.monticore.grammar.grammar._symboltable.MCGrammarSymbol;
import de.monticore.grammar.grammar_withconcepts.Grammar_WithConceptsMill;
import de.monticore.grammar.grammar_withconcepts._parser.Grammar_WithConceptsParser;
import de.monticore.grammar.grammar_withconcepts._symboltable.Grammar_WithConceptsPhasedSTC;
import de.monticore.grammar.grammar_withconcepts._symboltable.IGrammar_WithConceptsArtifactScope;
import de.monticore.grammar.grammar_withconcepts._symboltable.IGrammar_WithConceptsGlobalScope;
import de.monticore.io.paths.MCPath;
import de.se_rwth.commons.Names;
import de.se_rwth.commons.logging.Log;
import de.se_rwth.commons.logging.LogStub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import static de.monticore.codegen.mc2cd.TestHelper.createGlobalScope;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test for the MontiCore parser generator.
 * generates parser files and checks the correctness of the GrammarNameAntlr.g4 file
 */

public class ParserGeneratorTest {

  private GlobalExtensionManagement glex;

  private MCPath modelPath;

  private File outputPath;

  @BeforeEach
  public void setupMill(){
    LogStub.init();
    Log.enableFailQuick(false);
    Grammar_WithConceptsMill.reset();
    CD4CodeMill.reset();
    Grammar_WithConceptsMill.init();
    createGlobalScope(new MCPath(Paths.get("src/test/resources")));
    CD4CodeMill.init();
  }


  @BeforeEach
  public void setUp() {
    this.glex = new GlobalExtensionManagement();
    Path modelPathPath = Paths.get("src/test/resources");
    outputPath = new File("target/generated-test-sources");
    this.modelPath = new MCPath(modelPathPath, outputPath.toPath());
  }

  @Test
  public void testAutomatonSTParserGeneration() {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/AutomatonST.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testExpressionParserGeneration() throws IOException {
    Grammar_WithConceptsParser parser = Grammar_WithConceptsMill.parser();
    Optional<ASTMCGrammar> ast = parser
        .parse("src/test/resources/de/monticore/expression/Expression.mc4");
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testCdAttributesParserGeneration() {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/CdAttributes.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testSubsubgrammarParserGeneration() {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/inherited/subsub/Subsubgrammar.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
  }

  @Test
  public void testSubgrammarParserGeneration() {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/inherited/sub/Subgrammar.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
            new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
   }


  @Test
  public void testActionParserGeneration() {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/Action.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        new File("target/generated-test-sources/parsertest"));
    assertEquals(0, Log.getFindingsCount());
  
    assertTrue(Log.getFindings().isEmpty());
  }


  /**
   * A marker interface of left-recursive productions (like the ITFPart interfaces of the
   * transformation languages) is not left-recursive itself: its rule calls the productions with
   * a single alternative, instead of inlining them, and only inlines the left-recursive ones,
   * which have no rule of their own.
   */
  @Test
  public void testMarkerInterfaceOfLeftRecursiveProds() throws IOException {
    Optional<ASTMCGrammar> ast = new MontiCoreScript()
        .parseGrammar(Paths.get(new File(
            "src/test/resources/de/monticore/LeftRecursiveMarkerInterface.mc4").getAbsolutePath()));
    assertTrue(ast.isPresent());
    ASTMCGrammar grammar = ast.get();

    createSymbolsFromAST(Grammar_WithConceptsMill.globalScope(), ast.get());
    // The marker interfaces are not left-recursive (cf. LeftRecursionTest in monticore-grammar).
    // The generator is built with the previous version of monticore-grammar (bootstrapping), which
    // still marks them, therefore the marking of the current version is set here.
    grammar.getSymbol().getProd("Part").orElseThrow().setIsIndirectLeftRecursive(false);
    grammar.getSymbol().getProd("SubPart").orElseThrow().setIsIndirectLeftRecursive(false);
    File out = new File("target/generated-test-sources/parsertest");
    ParserGenerator.generateParser(glex, grammar, Grammar_WithConceptsMill.globalScope(), new MCPath(), new MCPath(),
        out);
    assertTrue(Log.getFindings().isEmpty(), Log.getFindings().toString());

    String g4 = Files.readString(out.toPath().resolve(
        "de/monticore/leftrecursivemarkerinterface/_parser/LeftRecursiveMarkerInterfaceAntlrParser.g4"));
    String part = getInterfaceRule(g4, "Part");
    assertTrue(part.contains("=nameExpression"), part);
    assertTrue(part.contains("=printStatement"), part);
    // the left-recursive productions are inlined
    assertTrue(part.contains("from rule Minus"), part);
    // and the marker interface SubPart is called, not flattened
    assertTrue(part.contains("=subPart"), part);
    assertFalse(part.contains("from rule Plus"), part);
    String subPart = getInterfaceRule(g4, "SubPart");
    assertTrue(subPart.contains("from rule Plus"), subPart);

    // the left-recursive interface still inlines all its productions
    String expression = getInterfaceRule(g4, "Expression");
    assertFalse(expression.contains("=nameExpression"), expression);
    assertTrue(expression.contains("from rule Plus"), expression);
  }

  /**
   * @return the antlr rule of the interface, up to the next production
   */
  protected String getInterfaceRule(String g4, String interfaceName) {
    int start = g4.indexOf("// ASTInterface " + interfaceName + "\n");
    assertTrue(start >= 0, "no rule for " + interfaceName + " in\n" + g4);
    int end = g4.indexOf("// AST", start + 1);
    return end < 0 ? g4.substring(start) : g4.substring(start, end);
  }

  private ASTMCGrammar createSymbolsFromAST(IGrammar_WithConceptsGlobalScope globalScope, ASTMCGrammar ast) {
    // Build grammar symbol table (if not already built)
    String qualifiedGrammarName = Names.getQualifiedName(ast.getPackageList(), ast.getName());
    Optional<MCGrammarSymbol> grammarSymbol = globalScope
        .resolveMCGrammarDown(qualifiedGrammarName);

    ASTMCGrammar result = ast;

    if (grammarSymbol.isPresent()) {
      result = grammarSymbol.get().getAstNode();
    } else {

      Grammar_WithConceptsPhasedSTC stCreator = new Grammar_WithConceptsPhasedSTC();
      IGrammar_WithConceptsArtifactScope artScope = stCreator.createFromAST(result);
      globalScope.addSubScope(artScope);
      globalScope.addLoadedFile(qualifiedGrammarName);
    }

    MCGrammarSymbol symbol = result.getSymbol();
    for (MCGrammarSymbol it : MCGrammarSymbolTableHelper.getAllSuperGrammars(symbol)) {
      if (!it.getFullName().equals(symbol.getFullName())) {
        Reporting.reportOpenInputFile(Optional.empty(),
            Paths.get(it.getFullName().replaceAll("\\.", "/").concat(".mc4")));
        Reporting.reportOpenInputFile(Optional.empty(),
            Paths.get(it.getFullName().replaceAll("\\.", "/").concat(".cd")));
      }
    }

    return result;
  }

}
