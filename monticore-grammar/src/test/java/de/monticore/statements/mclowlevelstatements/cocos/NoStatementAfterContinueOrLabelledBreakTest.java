// (c) https://github.com/MontiCore/monticore
package de.monticore.statements.mclowlevelstatements.cocos;

import de.monticore.ast.util.ParentNodeTracker;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.statements.mclowlevelstatements._cocos.MCLowLevelStatementsASTLabelledBreakStatementCoCo;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements.TestExpressionsAndStatementsTool;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.tests.expressionsandstatements._cocos.ExpressionsAndStatementsCoCoChecker;
import de.monticore.tests.expressionsandstatements._visitor.ExpressionsAndStatementsTraverser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@TestWithMCLanguage(ExpressionsAndStatementsMill.class)
public class NoStatementAfterContinueOrLabelledBreakTest {
  TestExpressionsAndStatementsTool testTool;
  ExpressionsAndStatementsCoCoChecker checker;

  @BeforeEach
  public void init() {
    testTool = new TestExpressionsAndStatementsTool();
    checker = new ExpressionsAndStatementsCoCoChecker();
    ParentNodeTracker tracker = new ParentNodeTracker();
    ExpressionsAndStatementsTraverser traverser =
        ExpressionsAndStatementsMill.inheritanceTraverser();
    traverser.add4IVisitor(tracker);
    checker.setTraverser(traverser);
    checker.addCoCo((MCLowLevelStatementsASTLabelledBreakStatementCoCo)
        new NoStatementAfterContinueOrLabelledBreak(tracker));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { break l; }",
      "while (true) { x++; break l; }",
      // unreachable statement; not handled by this CoCo
      "while (true) { if (true) { break l; } x++; }",
      "for (int i = 0; i < 3; i++) { x++; break l; }",
      "switch (x) { case 1: break l; default: x++; break l; }"
  })
  public void testValidLabelledBreak(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { x++; continue; }",
      "for (int i = 0; i < 3; i++) { x++; continue; }",
  })
  public void testValidContinue(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { x++; break l; x++; }",
      "for (int i = 0; i < 3; i++) { x++; break l; x++; x++; }",
      "switch (x) { case 1: break l; x++; default: break l; }"
  })
  public void testInvalidLabelledBreak(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
    MCAssertions.assertHasFindingStartingWith("0xE0002");
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { x++; continue; x++; }",
      "for (int i = 0; i < 3; i++) { x++; continue; x++; }",
  })
  public void testInvalidContinue(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
    MCAssertions.assertHasFindingStartingWith("0xE0002");
  }

}
