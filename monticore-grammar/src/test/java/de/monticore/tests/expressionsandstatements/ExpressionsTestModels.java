// (c) https://github.com/MontiCore/monticore
package de.monticore.tests.expressionsandstatements;

import com.google.common.base.Preconditions;
import de.monticore.rte.tuples.Tuple2;
import org.junit.jupiter.params.provider.Arguments;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Contains test data for Expressions test
 * containing behavior and expected results.
 * For, e.g., interpreter/code generator
 */
public class ExpressionsTestModels {

  static public Stream<Arguments> getExpressionsCases() {
    return Stream.of(
        getArithmeticCases(),
        getComparisonCases(),
        getLogicalCases(),
        getBitExpressionsCases(),
        getOptionalOperatorCases(),
        getOptionalSimilarOperatorCases(),
        getTupleCases(),
        getOCLExpressionsCases(),
        getSetExpressionsCases(),
        getTypeCastingCases()
    ).flatMap(s -> s);
  }

  static protected Stream<Arguments> getArithmeticCases() {
    return Stream.of(
        Arguments.of("42", 42),
        Arguments.of("010", 10),
        Arguments.of("+42", 42),
        Arguments.of("-(4)", -4),
        Arguments.of("-(-4)", 4),
        Arguments.of("1 + 3", 4),
        Arguments.of("1 + 2.5", 3.5),
        Arguments.of("2.5 + 1", 3.5),
        Arguments.of("5L + 2.0", 7.0),
        Arguments.of("\"a\" + \"b\"", "ab"),
        Arguments.of("\"x\" + 1", "x1"),
        Arguments.of("1 + \"x\"", "1x"),
        Arguments.of("\"sum=\" + (1 + 2)", "sum=3"),
        Arguments.of("7 - 2", 5),
        Arguments.of("2 - 7", -5),
        Arguments.of("7 - 2.5", 4.5),
        Arguments.of("2.5 - 7", -4.5),
        Arguments.of("3 * 4", 12),
        Arguments.of("1.5 * 4", 6.0),
        Arguments.of("4 * 1.5", 6.0),
        Arguments.of("7 / 2", 3),
        Arguments.of("2 / 7", 0),
        Arguments.of("7 / 2.0", 3.5),
        Arguments.of("2.0 / 8", 0.25),
        Arguments.of("7 % 3", 1),
        Arguments.of("3 % 7", 3),
        Arguments.of("7.5 % 2", 1.5),
        Arguments.of("2 % 7.5", 2.0),
        Arguments.of("+7", 7),
        Arguments.of("-7", -7),
        Arguments.of("-(-7)", 7),
        Arguments.of("+2.5", 2.5),
        Arguments.of("-2.5", -2.5),
        Arguments.of("~0", -1),
        Arguments.of("~1", -2),
        Arguments.of("~7", -8),
        Arguments.of("~(1 + 2)", -4)
    );
  }

  static protected Stream<Arguments> getComparisonCases() {
    return Stream.of(
        Arguments.of("1 < 3", true),
        Arguments.of("3 < 1", false),
        Arguments.of("1 <= 1", true),
        Arguments.of("2 <= 1", false),
        Arguments.of("3 > 1", true),
        Arguments.of("1 > 3", false),
        Arguments.of("3 >= 3", true),
        Arguments.of("1 >= 3", false),
        Arguments.of("1 < 1.5", true),
        Arguments.of("1.5 < 1", false),
        Arguments.of("2.5 <= 2.5", true),
        Arguments.of("2.5 <= 2", false),
        Arguments.of("3.5 > 3", true),
        Arguments.of("3 > 3.5", false),
        Arguments.of("3.5 >= 3.5", true),
        Arguments.of("3 >= 3.5", false),
        Arguments.of("1 == 1", true),
        Arguments.of("1 == 2", false),
        Arguments.of("1 != 2", true),
        Arguments.of("2 != 2", false),
        Arguments.of("1 == 1.0", true),
        Arguments.of("1.0 == 1", true),
        Arguments.of("1.5 == 1.5", true),
        Arguments.of("1.5 == 1", false),
        Arguments.of("1 != 1.0", false),
        Arguments.of("3.0 != 3", false),
        Arguments.of("1.5 != 1", true),
        Arguments.of("true == true", true),
        Arguments.of("true == false", false),
        Arguments.of("false == true", false),
        Arguments.of("true != false", true),
        Arguments.of("false != false", false)
    );
  }

  static protected Stream<Arguments> getLogicalCases() {
    return Stream.of(
        Arguments.of("true && true", true),
        Arguments.of("true && false", false),
        Arguments.of("false && true", false),
        Arguments.of("false && false", false),
        Arguments.of("true || true", true),
        Arguments.of("true || false", true),
        Arguments.of("false || true", true),
        Arguments.of("false || false", false),
        Arguments.of("!true", false),
        Arguments.of("!false", true),
        Arguments.of("!(1 < 2)", false),
        Arguments.of("!(2 < 1)", true),
        Arguments.of("true & false", false),
        Arguments.of("true ^ true", false),
        Arguments.of("false | true", true),
        // fits here somewhat-ish
        Arguments.of("true ? 5 + 2 : -1", 7)
    );
  }

  static protected Stream<Arguments> getBitExpressionsCases() {
    return Stream.of(
        Arguments.of("1 << 3", 8),
        Arguments.of("16 >> 2", 4),
        Arguments.of("16 >>> 2", 4),
        Arguments.of("6 & 3", 2),
        Arguments.of("6 ^ 3", 5),
        Arguments.of("6 | 3", 7)
    );
  }

  static protected Stream<Arguments> getOptionalOperatorCases() {
    return Stream.of(
        Arguments.of("Optional.of(2) ?: 9", 2),
        Arguments.of("((Optional<int>)Optional.empty()) ?: 9", 9),
        Arguments.of("Optional.of(2) ?< 3", true),
        Arguments.of("((Optional<int>)Optional.empty()) ?< 1", false),
        Arguments.of("Optional.of(2) ?> 3", false),
        Arguments.of("Optional.of(2) ?<= 1", false),
        Arguments.of("Optional.of(2) ?<= 2", true),
        Arguments.of("Optional.of(2) ?< (true ? 3 : 1)", true),
        Arguments.of("Optional.of(2) ?<= 3", true),
        Arguments.of("Optional.of(2) ?>= 2", true),
        Arguments.of("Optional.of(2) ?== 2", true),
        Arguments.of("Optional.of(2) ?!= 2", false)
    );
  }

  static public Stream<Arguments> getOptionalSimilarOperatorCases() {
    return Stream.of(
        Arguments.of("Optional.of(2) ?~~ 2", true),
        Arguments.of("Optional.of(2) ?~~ 3", false),
        Arguments.of("Optional.of(2) ?~~ \"2\"", false),
        Arguments.of("((Optional<int>)Optional.empty()) ?~~ 2", false),
        Arguments.of("Optional.of(2) ?!~ 2", false),
        Arguments.of("Optional.of(2) ?!~ 3", true),
        Arguments.of("Optional.of(2) ?!~ \"2\"", true),
        Arguments.of("((Optional<int>)Optional.empty()) ?!~ 2", false)
    );
  }

  static public Stream<Arguments> getOptionalOperatorExtendedCases() {
    return Stream.of(
        getOptionalComparisonCases(),
        getOptionalElvisCases(),
        getOptionalSimilarPromotionCases(),
        getOptionalOperatorCompositionCases(),
        getOptionalOperatorSideEffectCases(),
        getOptionalOperatorUnionCases(),
        getOptionalOperatorTupleCases(),
        getNestedOptionalCases()
    ).flatMap(s -> s);
  }

  /**
   * Derived from {@link #getComparisonCases()}:
   * {@code Optional.of(a) ?OP b} equals {@code a OP b},
   * and an empty Optional always results in false.
   */
  static protected Stream<Arguments> getOptionalComparisonCases() {
    Pattern comparison = Pattern.compile("(.+) (<=|>=|==|!=|<|>) (.+)");
    Stream<Arguments> present = getComparisonCases().map(args -> {
      Matcher m = comparison.matcher((String) args.get()[0]);
      Preconditions.checkState(m.matches());
      return Arguments.of(
          "Optional.of(" + m.group(1) + ") ?" + m.group(2) + " " + m.group(3),
          args.get()[1]
      );
    });
    Stream<Arguments> empty = Stream.of("<", "<=", ">", ">=", "==", "!=")
        .map(op -> Arguments.of("((Optional<int>) ~~~) ?" + op + " 1", false));
    return Stream.concat(present, empty);
  }

  static protected Stream<Arguments> getOptionalElvisCases() {
    return Stream.of(
        Arguments.of("Optional.of(\"a\") ?: \"b\"", "a"),
        Arguments.of("((Optional<String>) ~~~) ?: \"b\"", "b"),
        Arguments.of("((Optional<int>) Optional.empty()) ?: 9", 9),
        // right associative
        Arguments.of("Optional.of(1) ?: Optional.of(2) ?: 9", 1),
        Arguments.of("((Optional<int>) ~~~) ?: Optional.of(2) ?: 9", 2),
        Arguments.of("((Optional<int>) ~~~) ?: ((Optional<int>) ~~~) ?: 9", 9),
        Arguments.of("(Optional.of(2) ?: 0) + 1", 3)
    );
  }

  static protected Stream<Arguments> getOptionalSimilarPromotionCases() {
    return Stream.of(
        // unlike ?==, ?~~ and ?!~ require the same actual type
        Arguments.of("Optional.of(2) ?~~ 2L", false),
        Arguments.of("Optional.of(2) ?!~ 2L", true)
    );
  }

  static protected Stream<Arguments> getOptionalOperatorCompositionCases() {
    return Stream.of(
        Arguments.of("(Optional.of(2) ?< 3) && (Optional.of(2) ?> 1)", true),
        Arguments.of("(Optional.of(2) ?== 2) ? 1 : 0", 1),
        Arguments.of("!(Optional.of(2) ?~~ 3)", true),
        // nested optional operators
        Arguments.of("Optional.of(true) ?== (Optional.of(2) ?< 3)", true),
        Arguments.of("Optional.of(2) ?< ((Optional.of(3) ?> 1) ? 5 : 0)", true)
    );
  }

  static protected Stream<Arguments> getOptionalOperatorSideEffectCases() {
    return Stream.of(
        // the left operand is evaluated exactly once and before the right one
        Arguments.of("int c = 0; Optional.of(c++) ?< c", true),
        Arguments.of("int c = 0; Optional.of(c++) ?== c", false),
        Arguments.of("int c = 0; Optional.of(c++) ?~~ c", false),
        Arguments.of("int c = 0; boolean b = Optional.of(c++) ?~~ 0; c", 1),
        // the right operand is only evaluated if required
        Arguments.of("int c = 0; int r = Optional.of(1) ?: c++; c", 0),
        Arguments.of("int c = 0; int r = ((Optional<int>) ~~~) ?: c++; c", 1),
        Arguments.of("int c = 0; boolean b = Optional.of(2) ?< c++; c", 1),
        Arguments.of("int c = 0; boolean b = ((Optional<int>) ~~~) ?< c++; c", 0),
        // both operands are Optionals, each is evaluated at most once;
        // the left one is unwrapped, resulting in int | Optional<int>
        Arguments.of("int c = 0; Optional.of(c++) ?: Optional.of(c++)", 0),
        Arguments.of(
            "int c = 0; (int | Optional<int>) r = Optional.of(c++) ?: Optional.of(c++); c",
            1
        ),
        Arguments.of(
            "int c = 0; ((Optional<int>) ~~~) ?: Optional.of(c++)",
            Optional.of(0)
        ),
        // nested: Optional<Optional<int>> ?: Optional<int> ?: int
        Arguments.of(
            "int c = 0; Optional.of(Optional.of(c++)) ?: Optional.of(c++) ?: c++",
            Optional.of(0)
        ),
        Arguments.of(
            "int c = 0; (Optional<int> | int) r ="
                + " Optional.of(Optional.of(c++)) ?: Optional.of(c++) ?: c++; c",
            1
        ),
        // the right operand need not be effectively final (no lambda)
        Arguments.of("int x = 1; x = 3; Optional.of(2) ?< x", true)
    );
  }

  static protected Stream<Arguments> getOptionalOperatorUnionCases() {
    return Stream.of(
        // ?: resulting in a union
        Arguments.of("Optional.of(2) ?: \"a\"", 2),
        Arguments.of("((Optional<int>) ~~~) ?: \"a\"", "a"),
        Arguments.of("(double) (Optional.of(2) ?: 2.5)", 2.0),
        // Optional of a union
        Arguments.of("Optional.of((int | String) \"a\") ?: 1", "a"),
        Arguments.of("((Optional<int | String>) ~~~) ?: 1", 1),
        Arguments.of("Optional.of((int | String) 1) ?~~ 1", true),
        Arguments.of("Optional.of((int | String) \"a\") ?~~ 1", false)
    );
  }

  /**
   * Tuples are compared with equals instead of ==,
   * and accessing the elements of a ?: result requires normalization.
   */
  static protected Stream<Arguments> getOptionalOperatorTupleCases() {
    return Stream.of(
        Arguments.of("Optional.of((1, 2)) ?: (3, 4)", Tuple2.of(1, 2)),
        Arguments.of("(Optional.of((1, 2)) ?: (3, 4))[1]", 2),
        Arguments.of("Optional.of((1, 2)) ?== (1, 2)", true),
        Arguments.of("Optional.of((1, 2)) ?== (1, 2.0)", true),
        Arguments.of("Optional.of((1, 2)) ?!= (1, 3)", true),
        // tuples and unions
        Arguments.of(
            "((Optional<(int, int)>) ~~~) ?: (3, \"a\")",
            Tuple2.of(3, "a")
        )
    );
  }

  static protected Stream<Arguments> getNestedOptionalCases() {
    return Stream.of(
        Arguments.of("(Optional.of(Optional.of(1)) ?: Optional.of(2)) ?: 3", 1),
        Arguments.of(
            "(Optional.of((Optional<int>) ~~~) ?: Optional.of(2)) ?: 3",
            3
        ),
        // right associative, resulting in a union: Optional<int> | int
        Arguments.of(
            "Optional.of(Optional.of(1)) ?: Optional.of(2) ?: 3",
            Optional.of(1)
        ),
        Arguments.of(
            "((Optional<Optional<int>>) ~~~) ?: Optional.of(2) ?: 3",
            2
        )
    );
  }

  static protected Stream<Arguments> getTupleCases() {
    return Stream.of(
        Arguments.of("(0, 3)", Tuple2.of(0, 3)),
        Arguments.of("(0, 3)[1]", 3),
        // specifically this case broke once,
        // due to a combination of CallExpression CTTI and Tuples
        Arguments.of(
            "(((byte, int) t) -> (0, t)) (((byte)1, 2))",
            Tuple2.of(0, Tuple2.of((byte) 1, 2))
        )
    );
  }

  static public Stream<Arguments> getOCLExpressionsCases() {
    return Stream.of(
        Arguments.of("if true then 5 else 2", 5),
        Arguments.of("true implies false", false),
        Arguments.of("true <=> false", false),
        Arguments.of("true <=> true", true),
        Arguments.of("false <=> true", false),
        Arguments.of("forall int x in [1, 2, 3] : x > 0", true),
        Arguments.of("forall int x in [1, 2, 3] : x < 0", false),
        Arguments.of("exists int x in [1, 2, 3] : x == 2", true),
        Arguments.of("exists int x in [1, 2, 3] : x == 4", false),
        Arguments.of("let int x = 5 in x + 2", 7),
        Arguments.of("let int x = 5; int y = 2 + x in x + y", 12),
        Arguments.of(
            "iterate { int x in [1, 2, 3]; int sum = 0 : sum = sum + x }",
            6
        ),
        Arguments.of("2 isin [1, 2, 3]", true),
        Arguments.of("2 notin [1, 2, 3]", false),
        Arguments.of("2 isin (true ? [1, 2] : [3])", true),
        Arguments.of("2 notin (true ? [1, 2] : [3])", false),
        Arguments.of("setand [true, true, false]", false),
        Arguments.of("setor [false, false, true]", true),
        Arguments.of("1 isin union {{1}, {2}, {3}}", true),
        Arguments.of("1 isin intersect {{1, 2}, {1, 3}}", true),
        Arguments.of("(any [1, 2]) isin [1, 2]", true),
        Arguments.of("(any [1, 2]) isin [2, 1]", true),
        Arguments.of("(any [1]) isin [2]", false)
    );
  }

  static protected Stream<Arguments> getSetExpressionsCases() {
    return Stream.of(
        Arguments.of("[1, 4..7, 33]",
            List.of(1, 4, 5, 6, 7, 33)),
        Arguments.of("[x + x | x in [1, 4..7, 33]]",
            List.of(2, 8, 10, 12, 14, 66)),
        Arguments.of("[x + x | x in [y + y | y in [1,2,3]]]",
            List.of(4, 8, 12)),
        Arguments.of(
            "[z + x | int x in [y + y | y in [1,2,3]], "
                + "int z in [1 + x, 2 + x]]",
            List.of(5, 6, 9, 10, 13, 14)),
        Arguments.of("3 isin ({1, 2} union {2, 3})", true),
        Arguments.of("5 isin ({1, 2} union {2, 3})", false),
        Arguments.of("1 isin ({1, 2} intersect {2, 3})", false),
        Arguments.of("2 isin ({1, 2} intersect {2, 3})", true),
        Arguments.of("1 isin ({1, 2, 3} \\ {2, 3})", true),
        Arguments.of("2 isin ({1, 2, 3} \\ {2, 3})", false),
        Arguments.of("[z | x in [1, 2, 3], int z = x + 1]",
            List.of(2, 3, 4)),
        Arguments.of("[x in [1,3] | true]", List.of(1, 3)),
        Arguments.of("[x in [1,2,3] | x % 2 == 1]", List.of(1, 3)),
        Arguments.of("{1, 4..6, 4}", Set.of(1, 4, 5, 6)),
        Arguments.of("[1, 0.5]", List.of(1.0, 0.5)),
        Arguments.of("[1..3, 0.5]", List.of(1.0, 2.0, 3.0, 0.5)),
        Arguments.of("{x * x | x in {1, 2, 3}}", Set.of(1, 4, 9)),
        Arguments.of("{x | x in {1, 2, 3, 4}, x % 2 == 0}", Set.of(2, 4))
    );
  }

  static public Stream<Arguments> getTypeCastingCases() {
    return Stream.of(
        Arguments.of("((int) 5.2)", 5),
        Arguments.of("(String)\"Hello\"", "Hello"),
        // Tuple
        Arguments.of("((double, double)) (0, 3)", Tuple2.of(0.0, 3.0)),
        Arguments.of("((double, double)) (((int, double)) (0, 3))", Tuple2.of(0.0, 3.0)),
        Arguments.of("(((double, int), double)) ((0, 0), 3)", Tuple2.of(Tuple2.of(0.0, 0), 3.0)),
        // Union (only trivial for now)
        Arguments.of("(double | float) 5", 5.0),
        // Lambda
        Arguments.of("((() -> double) (() -> 5))()", 5.0),
        Arguments.of("((int -> double) ((int x) -> x + 1))(2)", 3.0),
        Arguments.of("(((int, int) -> double) ((int x, int y) -> x + y))(2, 3)", 5.0),
        Arguments.of("(((boolean, int, int) -> double) ((boolean b, int x, int y) -> b ? x : y))(true, 1, 2)", 1.0),
        Arguments.of("((Object -> double) ((Object x) -> 1))(true && false)", 1.0),
        // Tuple + Union
        Arguments.of("(((double | int), double)) (0, 3)", Tuple2.of(0.0, 3.0)),
        // Union + Lambda
        Arguments.of("((() -> (double | float)) () ->  5)() + 2", 7.0),
        Arguments.of("((((() -> double) | (() -> float))) () ->  5)() + 2", 7.0)
    );
  }

}
