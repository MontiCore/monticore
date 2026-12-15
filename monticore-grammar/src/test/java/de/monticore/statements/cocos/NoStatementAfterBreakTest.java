// (c) https://github.com/MontiCore/monticore
package de.monticore.statements.cocos;

import de.monticore.ast.util.ParentNodeTracker;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.statements.mccommonstatements.cocos.NoStatementAfterBreak;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements.TestExpressionsAndStatementsTool;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.tests.expressionsandstatements._cocos.ExpressionsAndStatementsCoCoChecker;
import de.monticore.tests.expressionsandstatements._visitor.ExpressionsAndStatementsTraverser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@TestWithMCLanguage(ExpressionsAndStatementsMill.class)
public class NoStatementAfterBreakTest {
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
    checker.addCoCo(new NoStatementAfterBreak(tracker));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { break; }",
      "while (true) { x++; break; }",
      "for (int i = 0; i < 3; i++) { x++; break; }",
      // unreachable statement; not handled by this CoCo
      "while (true) { if (true) { break; } x++; }",
      "switch (x) { case 1: break; default: x++; break; }",
  })
  public void testValidBreak(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "while (true) { x++; break; x++; }",
      "for (int i = 0; i < 3; i++) { x++; break; x++; }",
      "switch (x) { case 1: break; x++; x++; default: break; }",
  })
  public void testInvalidBreak(String model) {
    ASTBehaviorInput ast = testTool.parse(model);
    testTool.createSymbolTable(ast);

    checker.checkAll(ast);
    MCAssertions.assertHasFindingStartingWith("0xE0003");
  }

}
