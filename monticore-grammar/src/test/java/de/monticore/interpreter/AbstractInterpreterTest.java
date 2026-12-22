// (c) https://github.com/MontiCore/monticore
package de.monticore.interpreter;

import de.monticore.interpreter.util.InterpreterAccess4Tests;
import de.monticore.runtime.junit.AbstractMCTest;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.symbols.basicsymbols.BasicSymbolsMill;
import de.monticore.symbols.basicsymbols._symboltable.IBasicSymbolsGlobalScope;
import de.monticore.symbols.basicsymbols._symboltable.VariableSymbol;
import de.monticore.symbols.util.Class2MCTestUtil;
import de.monticore.temporals.MCPeriod;
import de.monticore.tests.expressionsandstatements.ExpressionsAndStatementsMill;
import de.monticore.tests.expressionsandstatements.TestExpressionsAndStatementsTool;
import de.monticore.tests.expressionsandstatements._ast.ASTBehaviorInput;
import de.monticore.types3.temporal.TemporalSymTypeFactory;
import de.monticore.values.MCValue;
import de.monticore.values.MCValueObject;
import de.se_rwth.commons.logging.LogStub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;

import static de.monticore.types.check.DefsTypeBasic.variable;
import static de.monticore.types3.util.DefsTypesForTests.inScope;
import static org.junit.jupiter.api.Assertions.*;

public abstract class AbstractInterpreterTest extends AbstractMCTest {

  TestExpressionsAndStatementsTool testTool =
      new TestExpressionsAndStatementsTool();

  @BeforeEach
  public void setup() {
    LogStub.initPlusLog();
    TestExpressionsAndStatementsTool.initLanguage();
    Class2MCTestUtil.initializeClass2MC4OOSymbols();

    addTemporalVarsToInterpreter();
  }

  @Deprecated() // see testTemporalParserFails() below
  public void addTemporalVarsToInterpreter() {
    IBasicSymbolsGlobalScope globalScope = BasicSymbolsMill.globalScope();
    VariableSymbol varSymTime = variable("localTime", TemporalSymTypeFactory.createDayTime());
    VariableSymbol varSymDate = variable("localDate", TemporalSymTypeFactory.createTimePoint());
    VariableSymbol varSymMCPeriod1 = variable("mcPeriod1", TemporalSymTypeFactory.createPeriod());
    VariableSymbol varSymMCPeriod2 = variable("mcPeriod2", TemporalSymTypeFactory.createPeriod());
    varSymTime = inScope(globalScope, varSymTime);
    varSymDate = inScope(globalScope, varSymDate);
    varSymMCPeriod1 = inScope(globalScope, varSymMCPeriod1);
    varSymMCPeriod2 = inScope(globalScope, varSymMCPeriod2);
    InterpreterAccess4Tests interpreter = testTool.getInterpreter();

    interpreter.addVariable(varSymTime, new MCValueObject(LocalTime.of(12, 0, 0)));
    interpreter.addVariable(varSymDate, new MCValueObject(LocalDate.of(2000, 1, 1)));
    interpreter.addVariable(varSymMCPeriod1, new MCValueObject(new MCPeriod(
     Period.of(1, 1, 1),
     Duration.of(1, ChronoUnit.HOURS)))
    );
    interpreter.addVariable(varSymMCPeriod2, new MCValueObject(new MCPeriod(
     Period.of(2, 2, 2),
     Duration.of(2, ChronoUnit.HOURS)))
    );
  }

  /* TODO Remove once parser can handle this. Delete addTemporalVarsToInterpreter
      and replace existing tests in ExpressionsTestModels accordingly. */
  @Test
  public void testTemporalParserFails() throws IOException {
    ExpressionsAndStatementsMill.parser().parse_String("d\"1999-12-30\" >= d\"1999-12-12\"");
    MCAssertions.assertHasFindingStartingWith("no viable alternative");
  }

  /**
   * Executes the model and compares the result with the expected value.
   *
   * @param modelStr      the model to execute
   * @param expectedValue the expected value
   */
  protected void checkValue(String modelStr, Object expectedValue) {
    MCValue value = interpret(modelStr);
    checkValue(value, expectedValue);
  }

  /**
   * compares the given interpretation result with the expected value.
   *
   * @param value         the interpretation result
   * @param expectedValue the expected value
   */
  protected void checkValue(MCValue value, Object expectedValue) {
    // handle numbers, as they are represented differently in the interpreter
    try {
      if (expectedValue instanceof Byte) {
        assertEquals(expectedValue, value.asByte());
      }
      else if (expectedValue instanceof Short) {
        assertEquals(expectedValue, value.asShort());
      }
      else if (expectedValue instanceof Character) {
        assertEquals(expectedValue, value.asChar());
      }
      else if (expectedValue instanceof Integer) {
        assertEquals(expectedValue, value.asInt());
      }
      else if (expectedValue instanceof Long) {
        assertEquals(expectedValue, value.asLong());
      }
      else if (expectedValue instanceof Float) {
        assertEquals(expectedValue, value.asFloat());
      }
      else if (expectedValue instanceof Double) {
        assertEquals(expectedValue, value.asDouble());
      }
      else {
        assertEquals(expectedValue, value.asNativeObject());
      }
    }
    catch (RuntimeException e) {
      System.out.println(
          "Exception while comparing." + System.lineSeparator()
              + "Type: " + value.printType() + System.lineSeparator()
              + "Value: " + value.printValue() + System.lineSeparator()
              + "Expected: " + expectedValue
      );
      fail(e);
    }
  }

  protected MCValue interpret(String modelStr) {
    return interpret(modelStr, false);
  }

  protected MCValue interpret(String modelStr, boolean withLog) {
    ASTBehaviorInput ast = testTool.getASTWithSymbolTable(modelStr);
    return testTool.interpret(ast, withLog);
  }

  // helper

  protected <T> T interpretAndCast(String modelStr) {
    MCValue value = interpret(modelStr);
    Object valueObj = value.asNativeObject();
    @SuppressWarnings("unchecked")
    T casted = (T) valueObj;
    return casted;
  }

}
