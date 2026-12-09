/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mccollectiontypes.cocos;

import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.symbols.util.Class2MCTestUtil;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements.TestExpressionsAndStatementsTool;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.tests.expressionsandstatements._cocos.ExpressionsAndStatementsCoCoChecker;
import de.monticore.types.mcshortcollectiontypes.cocos.ShortOptionalTypeArgumentIsNotOptional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link OptionalTypeArgumentIsNotOptional}
 * and {@link ShortOptionalTypeArgumentIsNotOptional}.
 */
@TestWithMCLanguage(ExpressionsAndStatementsMill.class)
public class OptionalTypeArgumentIsNotOptionalTest {

  TestExpressionsAndStatementsTool testTool;
  ExpressionsAndStatementsCoCoChecker checker;

  @BeforeEach
  public void init() {
    TestExpressionsAndStatementsTool.initLanguage();
    Class2MCTestUtil.initializeClass2MC4OOSymbols();
    testTool = new TestExpressionsAndStatementsTool();
    checker = new ExpressionsAndStatementsCoCoChecker();
    checker.setTraverser(ExpressionsAndStatementsMill.inheritanceTraverser());
    checker.addCoCo(new OptionalTypeArgumentIsNotOptional());
    checker.addCoCo(new ShortOptionalTypeArgumentIsNotOptional());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "Optional<int> x;",
      "int? x;",
      "List<Optional<int>> x;",
      "Optional<List<int>> x;",
      "List<int?> x;",
      "Optional<int>[] x;",
      "Optional<Optional<int>[]> x;",
  })
  public void testValid(String model) {
    check(model);
    MCAssertions.assertNoFindings();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "Optional<Optional<int>> x;",
      "Optional<int?> x;",
      "Optional<int>? x;",
      "int?? x;",
      "Optional<List<int>?> x;",
  })
  public void testInvalid(String model) {
    check(model);
    MCAssertions.assertHasFindingStartingWith(
        OptionalTypeArgumentIsNotOptional.ERROR_CODE);
  }

  protected void check(String model) {
    ASTBehaviorInput ast = testTool.getASTWithSymbolTable(model);
    MCAssertions.assertNoFindings();
    checker.checkAll(ast);
  }

}
