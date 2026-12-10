/* (c) https://github.com/MontiCore/monticore */
package de.monticore.types.mccollectiontypes.cocos;

import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.symbols.basicsymbols._symboltable.IBasicSymbolsScope;
import de.monticore.symbols.basicsymbols._symboltable.TypeVarSymbol;
import de.monticore.symbols.util.Class2MCTestUtil;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements.TestExpressionsAndStatementsTool;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.tests.expressionsandstatements._cocos.ExpressionsAndStatementsCoCoChecker;
import de.monticore.types.check.SymTypeExpression;
import de.monticore.types.mccollectiontypes.types3.util.MCCollectionSymTypeFactory;
import de.monticore.types.mcshortcollectiontypes.cocos.ShortOptionalTypeArgumentIsNotOptional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static de.monticore.types.check.SymTypeExpressionFactory.createTypeVariable;
import static de.monticore.types3.util.DefsTypesForTests.inScope;
import static de.monticore.types3.util.DefsTypesForTests.typeVariable;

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
    addTypeVariables();
  }

  /**
   * K, OptK extends Optional<K>, OptChain extends OptK,
   * OptAndK extends Optional<K> & K, NotOpt extends List<K>
   */
  protected void addTypeVariables() {
    IBasicSymbolsScope gs = ExpressionsAndStatementsMill.globalScope();
    TypeVarSymbol k = inScope(gs, typeVariable("K"));
    SymTypeExpression optOfK =
        MCCollectionSymTypeFactory.createOptional(createTypeVariable(k));
    TypeVarSymbol optK = inScope(gs, typeVariable("OptK", List.of(optOfK)));
    inScope(gs, typeVariable("OptChain", List.of(createTypeVariable(optK))));
    inScope(gs, typeVariable("OptAndK",
        List.of(optOfK, createTypeVariable(k))));
    inScope(gs, typeVariable("NotOpt", List.of(
        MCCollectionSymTypeFactory.createList(createTypeVariable(k)))));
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
      "Optional<K> x;",
      "K? x;",
      "Optional<NotOpt> x;",
      "OptK x;",
      "List<OptK> x;",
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
      "Optional<OptK> x;",
      "OptK? x;",
      "Optional<OptChain> x;",
      "OptChain? x;",
      "Optional<OptAndK> x;",
      "OptAndK? x;",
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
