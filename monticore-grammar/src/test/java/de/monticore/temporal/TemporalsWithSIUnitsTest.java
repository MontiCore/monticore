/* (c) https://github.com/MontiCore/monticore */
package de.monticore.temporal;

import de.monticore.expressions.commonexpressions._ast.ASTConditionalExpression;
import de.monticore.expressions.commonexpressions._ast.ASTLessThanExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTLiteralExpression;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.siunit.siunitliterals._ast.ASTSIUnitLiteral;
import de.monticore.temporal.detemporals._ast.ASTDETime;
import de.monticore.temporal.temporalswithsiunitstest.TemporalsWithSIUnitsTestMill;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * A German time such as 12 Uhr and an SI unit literal such as 12 s have the same shape:
 * a number followed by a word. In expressions, both are alternatives of Literal.
 * With the stream expression "a : b", 12:30 Uhr could also be read as 12 : (30 Uhr).
 */
@TestWithMCLanguage(TemporalsWithSIUnitsTestMill.class)
public class TemporalsWithSIUnitsTest {

  @ParameterizedTest(name = "Input: {0}")
  @MethodSource("comparisons")
  void testComparison(String input, Class<?> literalClass) throws IOException {
    ASTExpression expr = TemporalsWithSIUnitsTestMill.parser().parse_StringExpression(input)
        .orElseGet(MCAssertions::failAndPrintFindings);

    ASTLessThanExpression lessThan = Assertions.assertInstanceOf(ASTLessThanExpression.class, expr);
    ASTLiteralExpression right =
        Assertions.assertInstanceOf(ASTLiteralExpression.class, lessThan.getRight());
    Assertions.assertInstanceOf(literalClass, right.getLiteral());
  }

  static Stream<Arguments> comparisons() {
    return Stream.of(
        Arguments.of("x < 12 Uhr", ASTDETime.class),
        Arguments.of("x < 12:30 Uhr", ASTDETime.class),
        Arguments.of("x < 12:30:15 Uhr", ASTDETime.class),
        Arguments.of("x < 5 m", ASTSIUnitLiteral.class),
        Arguments.of("x < 5.5 h", ASTSIUnitLiteral.class),
        Arguments.of("x < 12 s", ASTSIUnitLiteral.class)
    );
  }

  @ParameterizedTest(name = "Input: {0}")
  @MethodSource("conditionals")
  void testConditional(String input, Class<?> literalClass) throws IOException {
    ASTExpression expr = TemporalsWithSIUnitsTestMill.parser().parse_StringExpression(input)
        .orElseGet(MCAssertions::failAndPrintFindings);

    ASTConditionalExpression conditional =
        Assertions.assertInstanceOf(ASTConditionalExpression.class, expr);
    ASTLiteralExpression trueExpression = Assertions.assertInstanceOf(
        ASTLiteralExpression.class, conditional.getTrueExpression());
    Assertions.assertInstanceOf(literalClass, trueExpression.getLiteral());
  }

  static Stream<Arguments> conditionals() {
    return Stream.of(
        Arguments.of("b ? 12 Uhr : y", ASTDETime.class),
        Arguments.of("b ? 12:30 Uhr : y", ASTDETime.class),
        Arguments.of("b ? 5 m : y", ASTSIUnitLiteral.class)
    );
  }
}
