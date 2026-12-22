/* (c) https://github.com/MontiCore/monticore */
package de.monticore.temporal;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * The known incompatibilities of the temporal grammars with other grammars, found by
 * {@link AbstractTemporalCompatibilityTest}. Each entry skips the matching test cases and
 * names the reason, so that fixing a defect means removing its entries.
 */
public class KnownTemporalIncompatibilities {

  /**
   * @param host    the simple name of the test class, e.g. {@code TemporalsWithMCJavaLiteralsTest},
   *                or {@code null} for all hosts
   * @param context the context of the test, e.g. "standalone", or {@code null} for all contexts
   * @param input   the inputs that are affected
   * @param reason  the defect and its cause
   */
  protected record Incompatibility(String host, String context, Predicate<String> input,
                                   String reason) {
  }

  // The closing quote of an escaped literal and the opening quote of the next one enclose
  // a String token of MCCommonLiterals, e.g. '" < d"' in 'd"12:00" < d"13:00"'
  protected static final String TWO_ESCAPED_LITERALS =
      "D7: two escaped literals in one input are lexed as one String";

  // "12 Uhr" also has the shape of an SI unit literal, which has priority 10 among the
  // literals; "Uhr" is then taken as a unit name and rejected. Fixed by #444.
  protected static final String GERMAN_TIME_AS_SI_UNIT_LITERAL =
      "D17: a German time without minutes is parsed as an SI unit literal in expressions";

  // A German time without minutes that is not part of a German date-time
  protected static final Pattern GERMAN_TIME_WITHOUT_MINUTES =
      Pattern.compile("(?<![\\d:.]\\s?)\\b\\d+ Uhr");

  protected static final List<Incompatibility> INCOMPATIBILITIES = List.of(
      new Incompatibility(null, "escaped", KnownTemporalIncompatibilities::hasTwoEscapedLiterals,
          TWO_ESCAPED_LITERALS),
      new Incompatibility(null, "escaped expression",
          KnownTemporalIncompatibilities::hasTwoEscapedLiterals, TWO_ESCAPED_LITERALS),
      new Incompatibility("TemporalsWithSIUnitLiteralsTest", "expression",
          KnownTemporalIncompatibilities::hasGermanTimeWithoutMinutes,
          GERMAN_TIME_AS_SI_UNIT_LITERAL),
      new Incompatibility("TemporalsWithTimeTriggerConditionsTest", "expression",
          KnownTemporalIncompatibilities::hasGermanTimeWithoutMinutes,
          GERMAN_TIME_AS_SI_UNIT_LITERAL)
  );

  protected static boolean hasTwoEscapedLiterals(String input) {
    return input.indexOf("d\"") != input.lastIndexOf("d\"");
  }

  protected static boolean hasGermanTimeWithoutMinutes(String input) {
    return GERMAN_TIME_WITHOUT_MINUTES.matcher(input).find();
  }

  public static Optional<String> reason(String host, String context, String input) {
    return INCOMPATIBILITIES.stream()
        .filter(entry -> entry.host() == null || entry.host().equals(host))
        .filter(entry -> entry.context() == null || entry.context().equals(context))
        .filter(entry -> entry.input().test(input))
        .map(Incompatibility::reason)
        .findFirst();
  }
}
