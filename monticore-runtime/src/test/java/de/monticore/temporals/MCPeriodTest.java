package de.monticore.temporals;

import de.monticore.runtime.junit.AbstractMCTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.*;
import java.time.temporal.Temporal;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class MCPeriodTest extends AbstractMCTest {
  // Periods
  protected final static Period onePeriod = Period.of(1, 1, 1);
  protected final static Period twoPeriod = Period.of(2, 2, 2);
  protected final static Period minusOnePeriod = Period.of(-1, -1, -1);
  // Durations
  protected final static Duration oneHour = Duration.ofHours(1);
  protected final static Duration twoHour = Duration.ofHours(2);
  protected final static Duration minusOneHour = Duration.ofHours(-1);
  // MCPeriods
  protected final static MCPeriod oneMC = new MCPeriod(onePeriod, oneHour);
  protected final static MCPeriod minusOneMC = new MCPeriod(minusOnePeriod, minusOneHour);
  protected final static MCPeriod twoMC = new MCPeriod(twoPeriod, twoHour);
  protected final static MCPeriod oneDay = new MCPeriod(Period.ofDays(1), Duration.ZERO);
  protected final static MCPeriod shortMonth =
      new MCPeriod(Period.ofDays(28), Duration.ZERO);
  protected final static MCPeriod longMonth =
      new MCPeriod(Period.ofDays(31), Duration.ZERO);
  protected final static MCPeriod shortDay = new MCPeriod(Period.ZERO, Duration.ofHours(23));
  protected final static MCPeriod longDay = new MCPeriod(Period.ZERO, Duration.ofHours(25));
  // Dates
  protected final static LocalDate y2kDateMin = LocalDate.of(2000, 1, 1);
  protected final static LocalDate y2kDateMax = LocalDate.of(2000, 12, 31);
  protected final static LocalDate unixDate = LocalDate.of(1970, 1, 1);
  // Times
  protected final static LocalTime minTime = LocalTime.of(0, 0, 0, 0);
  protected final static LocalTime maxTime = LocalTime.of(23, 59, 59, 999999999);
  protected final static OffsetTime minOffsetTime =
      OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
  protected final static OffsetTime maxOffsetTime =
      OffsetTime.of(23, 59, 59, 999999999, ZoneOffset.MAX);

  @ParameterizedTest
  @MethodSource("getValidCalcCases")
  public void testCalcPeriodValid(Temporal start, Temporal end, MCPeriod expected) {
    MCPeriod result = MCPeriod.between(start, end);
    assertEquals(expected, result);
  }

  @ParameterizedTest
  @MethodSource("getInvalidCalcCases")
  public void testCalcPeriodInvalid(Temporal start, Temporal end) {
    assertThrows(IllegalArgumentException.class, () -> MCPeriod.between(start, end));
  }

  @ParameterizedTest
  @MethodSource("getValidDateCases")
  public void testNormalizeDateValid(Temporal date, LocalDate expected) {
    Optional<LocalDate> normalized = MCPeriod.normalizeDate(date);
    assertTrue(normalized.isPresent());
    assertEquals(expected, normalized.get());
  }

  @ParameterizedTest
  @MethodSource("getInvalidDateCases")
  public void testNormalizeDateInvalid(Temporal date) {
    Optional<LocalDate> normalized = MCPeriod.normalizeDate(date);
    assertFalse(normalized.isPresent());
  }

  @ParameterizedTest
  @MethodSource("getValidTimeCases")
  public void testNormalizeTimeValid(Temporal time, OffsetTime expected) {
    Optional<OffsetTime> normalized = MCPeriod.normalizeTime(time);
    assertTrue(normalized.isPresent());
    assertEquals(expected, normalized.get());
  }

  @ParameterizedTest
  @MethodSource("getInvalidTimeCases")
  public void testNormalizeTimeInvalid(Temporal time) {
    Optional<OffsetTime> normalized = MCPeriod.normalizeTime(time);
    assertFalse(normalized.isPresent());
  }

  @ParameterizedTest
  @MethodSource("getArithmeticCases")
  public void testArithmeticValid(MCPeriod actual, MCPeriod expected) {
    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @MethodSource("getComparisonCases")
  public void testComparison(boolean actual, boolean expected) {
    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @MethodSource("getNormalizedMinCases")
  public void testNormalizedMin(MCPeriod input, MCPeriod expected) {
    MCPeriod actual = input.getExtreme(false);
    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @MethodSource("getNormalizedMaxCases")
  public void testNormalizedMax(MCPeriod input, MCPeriod expected) {
    MCPeriod actual = input.getExtreme(true);
    assertEquals(expected, actual);
  }

  private static Stream<Arguments> getValidCalcCases() {
    return Stream.of(
        Arguments.of(LocalDateTime.of(unixDate, minTime), LocalDateTime.of(y2kDateMax, maxTime),
          new MCPeriod(Period.of(30, 11, 30), Duration.parse("PT23H59M59.999999999S"))),
        Arguments.of(LocalDateTime.of(y2kDateMax, maxTime), LocalDateTime.of(unixDate, minTime),
          new MCPeriod(Period.of(-30, -11, -30), Duration.parse("-PT23H59M59.999999999S")))
    );
  }

  private static Stream<Arguments> getInvalidCalcCases() {
    return Stream.of(
        Arguments.of(y2kDateMin, maxTime),
        Arguments.of(minOffsetTime, unixDate)
    );
  }

  private static Stream<Arguments> getValidDateCases() {
    return Stream.of(
        Arguments.of(unixDate, unixDate),
        Arguments.of(LocalDateTime.of(unixDate, minTime), unixDate),
        Arguments.of(
            OffsetDateTime.of(LocalDateTime.of(y2kDateMax, maxTime), ZoneOffset.UTC), y2kDateMax
        )
    );
  }

  private static Stream<Arguments> getInvalidDateCases() {
    return Stream.of(
        Arguments.of(minTime),
        Arguments.of(maxOffsetTime)
    );
  }

  private static Stream<Arguments> getValidTimeCases() {
    return Stream.of(
        Arguments.of(minTime, minOffsetTime),
        Arguments.of(LocalDateTime.of(unixDate, minTime), minOffsetTime),
        Arguments.of(OffsetDateTime.of(LocalDateTime.of(y2kDateMax, maxTime), ZoneOffset.MAX),
            maxOffsetTime
        )
    );
  }

  private static Stream<Arguments> getInvalidTimeCases() {
    return Stream.of(Arguments.of(y2kDateMax));
  }

  private static Stream<Arguments> getArithmeticCases() {
    return Stream.of(
      Arguments.of(oneMC.minus(twoMC), minusOneMC),
      Arguments.of(oneMC.plus(oneMC), twoMC)
    );
  }

  private static Stream<Arguments> getComparisonCases() {
    return Stream.of(
      // x guaranteed to be longer than y
      Arguments.of(oneMC.greaterThan(minusOneMC), true),
      Arguments.of(oneDay.greaterThan(oneMC), false),
      // x guaranteed to be shorter than y
      Arguments.of(oneDay.lessThan(oneMC), true),
      Arguments.of(twoMC.lessThan(oneDay), false),
      // x guaranteed to be at least as long as y
      Arguments.of(oneDay.greaterEqual(shortDay), true),
      Arguments.of(longDay.greaterEqual(shortMonth), false),
      // x guaranteed to be at most as long as y
      Arguments.of(shortDay.lessEqual(oneDay), true),
      Arguments.of(longDay.lessEqual(shortDay), false),
      // x equal y
      Arguments.of(oneMC.equals(new MCPeriod(onePeriod, oneHour)), true),
      Arguments.of(longMonth.equals(shortMonth), false)
    );
  }

  private static Stream<Arguments> getNormalizedMinCases() {
    return Stream.of(
      Arguments.of(new MCPeriod(Period.parse("P1097D"), Duration.ZERO),
          new MCPeriod(Period.parse("P3Y1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P1097D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P3Y1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("PT26H")),
          new MCPeriod(Period.parse("P1D"), Duration.parse("PT1H"))),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("-PT26H")),
          new MCPeriod(Period.parse("-P1D"), Duration.parse("-PT1H"))),
      Arguments.of(new MCPeriod(Period.parse("P32D"), Duration.ZERO),
          new MCPeriod(Period.parse("P1M1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P32D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P1M1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("PT24H")),
          new MCPeriod(Period.ZERO, Duration.parse("PT24H"))),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("-PT24H")),
          new MCPeriod(Period.ZERO, Duration.parse("-PT24H"))),
      Arguments.of(new MCPeriod(Period.parse("P29D"), Duration.ZERO),
          new MCPeriod(Period.parse("P29D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P29D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P29D"), Duration.ZERO))
    );
  }

  private static Stream<Arguments> getNormalizedMaxCases() {
    return Stream.of(
      Arguments.of(new MCPeriod(Period.parse("P1097D"), Duration.ZERO),
          new MCPeriod(Period.parse("P3Y2D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P1097D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P3Y2D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("P2Y-97D"), Duration.ZERO),
          new MCPeriod(Period.parse("P2Y-3M-8D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("P2Y1M-97D"), Duration.ZERO),
          new MCPeriod(Period.parse("P2Y-2M-8D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("P2Y-1M97D"), Duration.ZERO),
          new MCPeriod(Period.parse("P2Y2M8D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("P2Y-1M"), Duration.ofDays(28).plusHours(-1)),
          new MCPeriod(Period.parse("P2Y"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("P2Y1M"), Duration.ofDays(-28).plusHours(1)),
          new MCPeriod(Period.parse("P2Y"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("PT24H")),
          new MCPeriod(Period.parse("P1D"), Duration.parse("PT1H"))),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("-PT24H")),
          new MCPeriod(Period.parse("P-1D"), Duration.parse("PT-1H"))),
      Arguments.of(new MCPeriod(Period.parse("P29D"), Duration.ZERO),
          new MCPeriod(Period.parse("P1M1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P29D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P1M1D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("PT26H")),
          new MCPeriod(Period.parse("P1D"), Duration.parse("PT3H"))),
      Arguments.of(new MCPeriod(Period.ZERO, Duration.parse("-PT26H")),
          new MCPeriod(Period.parse("-P1D"), Duration.parse("-PT3H"))),
      Arguments.of(new MCPeriod(Period.parse("P32D"), Duration.ZERO),
          new MCPeriod(Period.parse("P1M4D"), Duration.ZERO)),
      Arguments.of(new MCPeriod(Period.parse("-P32D"), Duration.ZERO),
          new MCPeriod(Period.parse("-P1M4D"), Duration.ZERO))
    );
  }
}
