/* (c) https://github.com/MontiCore/monticore */
package de.monticore.temporal;

import de.monticore.expressions.commonexpressions._ast.ASTConditionalExpression;
import de.monticore.expressions.commonexpressions._ast.ASTLessThanExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTLiteralExpression;
import de.monticore.expressions.streamexpressions._ast.ASTAppendStreamExpression;
import de.monticore.runtime.junit.MCAssertions;
import de.monticore.runtime.junit.TestWithMCLanguage;
import de.monticore.siunit.siunitliterals._ast.ASTSIUnitLiteral;
import de.monticore.temporal.detemporals._ast.ASTDEDateTime;
import de.monticore.temporal.detemporals._ast.ASTDETime;
import de.monticore.temporal.isotemporals._ast.ASTISODateTime;
import de.monticore.temporal.temporalswithsiunitstest.TemporalsWithSIUnitsTestMill;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * A German time such as 12 Uhr and an SI unit literal such as 12 s have the same shape:
 * a number followed by a word. In expressions, both are alternatives of Literal.
 * With the stream expression "a : b", 12:30 Uhr could also be read as 12 : (30 Uhr).
 */
@TestWithMCLanguage(TemporalsWithSIUnitsTestMill.class)
public class TemporalsWithSIUnitsTest {

  @ParameterizedTest(name = "Input: {0}")
  @MethodSource("literalsInExpressions")
  void testLiteralInExpression(String input, Class<? extends ASTExpression> expressionClass,
      Function<ASTExpression, ASTExpression> operand, Class<?> literalClass) throws IOException {
    ASTExpression expr = TemporalsWithSIUnitsTestMill.parser().parse_StringExpression(input)
        .orElseGet(MCAssertions::failAndPrintFindings);

    Assertions.assertInstanceOf(expressionClass, expr);
    ASTLiteralExpression literal =
        Assertions.assertInstanceOf(ASTLiteralExpression.class, operand.apply(expr));
    Assertions.assertInstanceOf(literalClass, literal.getLiteral());
  }

  static Stream<Arguments> literalsInExpressions() {
    Function<ASTExpression, ASTExpression> left = e -> ((ASTLessThanExpression) e).getLeft();
    Function<ASTExpression, ASTExpression> right = e -> ((ASTLessThanExpression) e).getRight();
    Function<ASTExpression, ASTExpression> trueExpression =
        e -> ((ASTConditionalExpression) e).getTrueExpression();
    Function<ASTExpression, ASTExpression> streamRight =
        e -> ((ASTAppendStreamExpression) e).getRight();
    return Stream.of(
        Arguments.of("x < 12 Uhr", ASTLessThanExpression.class, right, ASTDETime.class),
        Arguments.of("x < 12:30 Uhr", ASTLessThanExpression.class, right, ASTDETime.class),
        Arguments.of("x < 12:30:15 Uhr", ASTLessThanExpression.class, right, ASTDETime.class),
        Arguments.of("12 Uhr < x", ASTLessThanExpression.class, left, ASTDETime.class),
        Arguments.of("12:30 Uhr < x", ASTLessThanExpression.class, left, ASTDETime.class),
        Arguments.of("x < 04.12.2017 12 Uhr", ASTLessThanExpression.class, right,
            ASTDEDateTime.class),
        Arguments.of("x < 04.12.2017 12:30 Uhr", ASTLessThanExpression.class, right,
            ASTDEDateTime.class),
        Arguments.of("x < 2017-12-04T12:30", ASTLessThanExpression.class, right,
            ASTISODateTime.class),
        Arguments.of("b ? 12 Uhr : y", ASTConditionalExpression.class, trueExpression,
            ASTDETime.class),
        Arguments.of("b ? 12:30 Uhr : y", ASTConditionalExpression.class, trueExpression,
            ASTDETime.class),
        Arguments.of("x : 12 Uhr", ASTAppendStreamExpression.class, streamRight,
            ASTDETime.class),
        Arguments.of("x : 12:30 Uhr", ASTAppendStreamExpression.class, streamRight,
            ASTDETime.class),
        // SI unit literals are not affected
        Arguments.of("x < 5 m", ASTLessThanExpression.class, right, ASTSIUnitLiteral.class),
        Arguments.of("x < 5.5 h", ASTLessThanExpression.class, right, ASTSIUnitLiteral.class),
        Arguments.of("x < 12 s", ASTLessThanExpression.class, right, ASTSIUnitLiteral.class),
        Arguments.of("12 s < x", ASTLessThanExpression.class, left, ASTSIUnitLiteral.class),
        Arguments.of("b ? 5 m : y", ASTConditionalExpression.class, trueExpression,
            ASTSIUnitLiteral.class),
        Arguments.of("x : 30 s", ASTAppendStreamExpression.class, streamRight,
            ASTSIUnitLiteral.class)
    );
  }
}
