// (c) https://github.com/MontiCore/monticore
package de.monticore.temporals;

import java.time.*;
import java.time.temporal.*;
import java.util.List;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.*;
import static java.time.ZoneOffset.UTC;

/**
 * This class combines the {@link Period} and {@link Duration} types. <br>
 * An {@link MCPeriod} can store year, month, day, seconds, and nanoseconds.
 * Also provides comparison operators to enable comparing (non-ambiguous) timespans.
 */
public class MCPeriod implements TemporalAmount {
  /** Used to store (context-dependent) year, month, and day */
  protected Period period;
  /** Used to store (context-independent) seconds and nanoseconds */
  protected Duration duration;

  public MCPeriod(Period period, Duration duration) {
    this.period = period;
    this.duration = duration;
  }

  /**
   * Gets the value of the requested unit.
   * <p>
   * This returns a value for each of the five supported units,
   * {@link ChronoUnit#YEARS YEARS}, {@link ChronoUnit#MONTHS MONTHS}, {@link ChronoUnit#DAYS DAYS},
   * {@link ChronoUnit#SECONDS SECONDS}, and {@link ChronoUnit#NANOS NANOS}. <br>
   * All other units throw an exception.
   *
   * @param unit the {@link TemporalUnit} for which to return the value
   * @return the long value of the unit
   * @throws UnsupportedTemporalTypeException if the unit is not supported
   */
  @Override
  public long get(TemporalUnit unit) {
    return switch (unit) {
      case YEARS, MONTHS, DAYS -> period.get(unit);
      case SECONDS, NANOS -> duration.get(unit);
      default -> throw new UnsupportedTemporalTypeException("Unsupported unit: " + unit);
    };
  }

  /**
   * Gets the list of units supported by this {@link MCPeriod}.
   *
   * @return a list containing the years, months, days, seconds, and nanos units
   */
  @Override
  public List<TemporalUnit> getUnits() {
    List<TemporalUnit> list = period.getUnits();
    list.addAll(duration.getUnits());
    return list;
  }

  /**
   * Returns a {@link Temporal} with this {@link MCPeriod} added.
   *
   * @param temporal the {@link Temporal} to add to
   * @return an object of the same type with this instance added
   */
  @Override
  public Temporal addTo(Temporal temporal) {
    return duration.addTo(period.addTo(temporal));
  }

  /**
   * Returns a {@link Temporal} with this {@link MCPeriod} subtracted.
   *
   * @param temporal the {@link Temporal} to subtract from
   * @return an object of the same type with this instance subtracted
   */
  @Override
  public Temporal subtractFrom(Temporal temporal) {
    return duration.subtractFrom(period.subtractFrom(temporal));
  }

  /**
   * Returns an {@link MCPeriod} with the specified {@link MCPeriod} added.
   *
   * @param other The {@link MCPeriod} to add
   * @return The result of the addition
   */
  public MCPeriod plus(MCPeriod other) {
    return new MCPeriod(
        this.period.plus(other.period),
        this.duration.plus(other.duration)
    );
  }

  /**
   * Returns an {@link MCPeriod} with the specified {@link MCPeriod} subtracted.
   *
   * @param other The {@link MCPeriod} to subtract
   * @return The result of the subtraction
   */
  public MCPeriod minus(MCPeriod other) {
    return new MCPeriod(
        this.period.minus(other.period),
        this.duration.minus(other.duration)
    );
  }

  /**
   * Returns an {@link MCPeriod} corresponding to this instance multiplied by a factor.
   *
   * @param factor The number to multiply by
   * @return The result of the multiplication
   */
  public MCPeriod multipliedBy(int factor) {
    return new MCPeriod(
        this.period.multipliedBy(factor),
        this.duration.multipliedBy(factor)
    );
  }

  /**
   * Calculates the {@link MCPeriod} between two {@link Temporal} instances.
   *
   * @param startInclusive The (inclusive) start date/time ("from")
   * @param endExclusive The (exclusive) end date/time ("to")
   * @return The difference in time between both events
   * @throws IllegalArgumentException If exactly one argument has no date component
   */
  public static MCPeriod between(Temporal startInclusive, Temporal endExclusive) {
    Period period = Period.ZERO;
    Optional<LocalDate> startDate = normalizeDate(startInclusive);
    Optional<LocalDate> endDate = normalizeDate(endExclusive);
    OffsetTime startTime = normalizeTime(startInclusive)
        .orElseGet(() -> OffsetTime.of(0, 0, 0, 0, UTC));
    OffsetTime endTime = normalizeTime(endExclusive)
        .orElseGet(() -> OffsetTime.of(0, 0, 0, 0, UTC));

    if (startDate.isPresent() && endDate.isPresent()) {
      period = Period.between(startDate.get(), endDate.get());
    }
    else if (startDate.isPresent() ^ endDate.isPresent()) {
      throw new IllegalArgumentException(
          "The operands have incompatible precision and cannot be calculated unambiguously."
      );
    }
    return new MCPeriod(period, Duration.between(startTime, endTime));
  }

  /**
   * Extracts an {@link OffsetTime} from a {@link Temporal}, falls back to {@link ZoneOffset#UTC}
   * at {@code 00:00:00} if no time could be extracted.
   *
   * @param temporal The {@link Temporal} to normalize
   * @return The time of day of the {@link Temporal} with the given {@link ZoneOffset}
   */
  protected static Optional<OffsetTime> normalizeTime(Temporal temporal) {
    return Optional.ofNullable(switch (temporal) {
      case LocalDateTime localDateTime -> localDateTime.toLocalTime().atOffset(UTC);
      case OffsetDateTime offsetDateTime -> offsetDateTime.toOffsetTime();
      case LocalTime localTime -> localTime.atOffset(UTC);
      case OffsetTime offsetTime -> offsetTime;
      default -> null;
    });
  }

  /**
   * Extracts the date from a {@link Temporal}
   *
   * @param temporal The {@link Temporal} to normalize
   * @return The date of the given {@link Temporal}, empty if none provided
   */
  protected static Optional<LocalDate> normalizeDate(Temporal temporal) {
    return Optional.ofNullable(switch (temporal) {
      case Year year -> year.atDay(1);
      case YearMonth yearMonth -> yearMonth.atDay(1);
      case LocalDate localDate -> localDate;
      case LocalDateTime localDateTime -> localDateTime.toLocalDate();
      case OffsetDateTime offsetDateTime -> offsetDateTime.toLocalDate();
      default -> null;
    });
  }

  /**
   * Checks if any of the units of this {@link MCPeriod} are negative.
   *
   * @return {@code true} if any unit of this {@link MCPeriod} is negative, otherwise {@code false}
   */
  public boolean isNegative() {
    return this.period.isNegative() || this.duration.isNegative();
  }

  /**
   * Compares two {@link MCPeriod} instances using {@code <}.
   *
   * @param other The MCPeriod to compare to
   * @return {@code true} if {@code this} is <i>guaranteed</i> to be shorter than {@code other},
   * otherwise {@code false}. <br>
   * If the comparison is context-dependent (e.g. {@code P1M < P30D}), returns {@code false}.
   */
  public boolean lessThan(MCPeriod other) {
    MCPeriod normalThis = this.getExtreme(true);
    MCPeriod normalOther = other.getExtreme(false);

    if (this.lessEqual(normalOther)) {
      return normalThis.period.toTotalMonths() < normalOther.period.toTotalMonths()
          || normalThis.period.getDays() < normalOther.period.getDays()
          || normalThis.duration.toSeconds() < normalOther.duration.toSeconds()
          || normalThis.duration.toNanos() < normalOther.duration.toNanos();
    }
    return false;
  }

  /**
   * Compares two {@link MCPeriod} instances using {@code <=}.
   *
   * @param other The {@link MCPeriod} to compare to
   * @return {@code true} if {@code this} is <i>guaranteed</i> to be at most as long as {@code other},
   * otherwise {@code false}. <br>
   * If the comparison is context-dependent (e.g. {@code P1M <= P30D}), returns {@code false}.
   */
  public boolean lessEqual(MCPeriod other) {
    MCPeriod normalThis = this.getExtreme(true);
    MCPeriod normalOther = other.getExtreme(false);

    return normalThis.period.toTotalMonths() <= normalOther.period.toTotalMonths()
        && normalThis.period.getDays() <= normalOther.period.getDays()
        && normalThis.duration.toSeconds() <= normalOther.duration.toSeconds()
        && normalThis.duration.toNanos() <= normalOther.duration.toNanos();
  }

  /**
   * Compares two {@link MCPeriod} instances using {@code >}.
   *
   * @param other The {@link MCPeriod} to compare to
   * @return {@code true} if {@code this} is <i>guaranteed</i> to be longer than {@code other},
   * otherwise {@code false}. <br>
   * If the comparison is context-dependent (e.g. {@code P1M > P30D}), returns {@code false}.
   */
  public boolean greaterThan(MCPeriod other) {
    MCPeriod normalThis = this.getExtreme(false);
    MCPeriod normalOther = other.getExtreme(true);

    if (this.greaterEqual(normalOther)) {
      return normalThis.period.toTotalMonths() > normalOther.period.toTotalMonths()
          || normalThis.period.getDays() > normalOther.period.getDays()
          || normalThis.duration.toSeconds() > normalOther.duration.toSeconds()
          || normalThis.duration.toNanos() > normalOther.duration.toNanos();
    }
    return false;
  }

  /**
   * Compares two {@link MCPeriod} instances using {@code >=}.
   *
   * @param other The {@link MCPeriod} to compare to
   * @return {@code true} if {@code this} is <i>guaranteed</i> to be at least as long as {@code other},
   * otherwise {@code false}. <br>
   * If the comparison is context-dependent (e.g. {@code P1M >= P30D}), returns {@code false}.
   */
  public boolean greaterEqual(MCPeriod other) {
    MCPeriod normalThis = this.getExtreme(false);
    MCPeriod normalOther = other.getExtreme(true);

    return normalThis.period.toTotalMonths() >= normalOther.period.toTotalMonths()
        && normalThis.period.getDays() >= normalOther.period.getDays()
        && normalThis.duration.toSeconds() >= normalOther.duration.toSeconds()
        && normalThis.duration.toNanos() >= normalOther.duration.toNanos();
  }

  /**
   * Normalizes the values of this {@link MCPeriod} by handling carryover in a lossy way. <br>
   * E.g. "P31DT25H" has a maximum of "P1M4DT2H" and a minimum of "P1M1D". <br>
   * Accounts for possible leap years, varying month lengths, and DST.
   * Leap seconds and uncommon edge cases are not accounted for.
   * <p>
   * The result of the conversion is another instance corresponding to {@code this},
   * converted to its minimum or maximum extreme.
   * <p>
   * The minimum is defined as the smallest amount of years, months, and days an
   * {@link MCPeriod} could describe. <br>
   * The maximum is defined as the largest amount of years, months, and days an
   * {@link MCPeriod} could describe.
   * <p>
   * Months are not converted to years, because one year is always 12 months long.
   *
   * @param max Whether to get the maximum extreme (true) or the minimum (false)
   * @return An {@link MCPeriod} instance corresponding to {@code this}, converted to its
   * minimum/maximum extreme
   */
  protected MCPeriod getExtreme(boolean max) {
    Period remPeriod = this.period;
    Duration remDuration = this.duration;
    int durationSign = 1;
    int periodSign = 1;
    // get absolute values
    if (this.period.getDays() < 0) {
      remPeriod = remPeriod.withDays(-remPeriod.getDays());
      periodSign = -1;
    }
    if (this.duration.isNegative()) {
      remDuration = remDuration.abs();
      durationSign = -1;
    }
    int[] minYears = { 366 + 365*3, 366 + 365*2, 366 + 365, 366 }; // max days in 1-4 years
    int[] maxYears = { 366 + 365*3, 365*3, 365*2, 365 }; // min days in 1-4 years
    int[] minMonths = { // max days in 1-11 months
      31*7 + 30*4, 31*6 + 30*4, 31*6 + 30*3, 31*5 + 30*3, 31*5 + 30*2,
      31*4 + 30*2, 31*3 + 30*2, 31*3 + 30, 31*2 + 30, 31*2, 31
    };
    int[] maxMonths = { // min days in 1-11 months
      31*6 + 30*4 + 28, 31*5 + 30*4 + 28, 31*5 + 30*3 + 28, 31*4 + 30*3 + 28, 31*4 + 30*2 + 28,
      31*3 + 30*2 + 28, 31*2 + 30*2 + 28, 31*2 + 30 + 28, 31 + 30 + 28, 31 + 28, 28
    };
    int minDstDay = 25; // max hours in a day
    int maxDstDay = 23; // min hours in a day
    // choose which extreme to determine
    int[] monthLengths = maxMonths;
    int[] yearLengths = maxYears;
    int dstDay = maxDstDay;
    if (!max) {
      monthLengths = minMonths;
      yearLengths = minYears;
      dstDay = minDstDay;
    }

    // period to years
    long years = 0;
    // break years down to < 4
    if (remPeriod.getDays() >= yearLengths[3]) {
      int extraYears = remPeriod.getDays() / yearLengths[0];
      remPeriod = remPeriod.minusDays(extraYears * (yearLengths[0]));
      remPeriod = remPeriod.withYears(extraYears * periodSign);
    }
    // add remaining years
    for (int i = 1; i < yearLengths.length; i++) {
      if (remPeriod.getDays() >= yearLengths[i]) {
        remPeriod = remPeriod.minusDays(yearLengths[i]);
        years = (4 - i) * periodSign;
        break;
      }
    }
    // duration to years
    // break years down to < 4
    if (remDuration.toDays() >= yearLengths[3]) {
      long extraYears = remDuration.dividedBy(Duration.ofDays(yearLengths[0]));
      remDuration = remDuration.minusDays(extraYears * (yearLengths[0]));
      years += extraYears * durationSign;
    }
    // add remaining years
    for (int i = 1; i < yearLengths.length; i++) {
      if (remDuration.toDays() >= yearLengths[i]) {
        remDuration = remDuration.minusDays(yearLengths[i]);
        years += (4 - i) * durationSign;
        break;
      }
    }
    remPeriod = remPeriod.plusYears(years);

    // duration to days
    long days = 0;
    if (remDuration.toHours() >= dstDay) {
      remDuration = remDuration.minusHours(dstDay);
      days += durationSign;
      if (remDuration.toHours() >= 24) {
        long normalDays = remDuration.dividedBy(Duration.ofHours(24));
        remDuration = remDuration.minusDays(normalDays);
        days += normalDays * durationSign;
      }
    }
    remPeriod = remPeriod.withDays(remPeriod.getDays() * periodSign);
    remPeriod = remPeriod.plusDays(days);
    periodSign = remPeriod.getDays() < 0 ? -1 : 1; // added duration to period, need to set sign again

    // days to months
    long months = 0;
    for (int i = 0; i < monthLengths.length; i++) {
      if (remPeriod.getDays() * periodSign >= monthLengths[i]) {
        remPeriod = remPeriod.minusDays(monthLengths[i] * periodSign);
        months = (11 - i) * periodSign;
        break;
      }
    }
    remPeriod = remPeriod.plusMonths(months);

    if (durationSign == -1) {
      remDuration = remDuration.negated();
    }
    return new MCPeriod(remPeriod, remDuration);
  }

  /** @return The year component of this {@link MCPeriod} */
  public int getYears() {
    return this.period.getYears();
  }

  /** @return The month component of this {@link MCPeriod} */
  public int getMonths() {
    return this.period.getMonths();
  }

  /** @return The day component of this {@link MCPeriod} */
  public int getDays() {
    return this.period.getDays();
  }

  /** @return The hour component of this {@link MCPeriod} */
  public int getHours() {
    return (int) this.duration.toHours();
  }

  /** @return The minute component of this {@link MCPeriod} */
  public int getMinutes() {
    return (int) this.duration.toMinutes();
  }

  /** @return The "second" component of this {@link MCPeriod} */
  public int getSeconds() {
    return (int) this.duration.getSeconds();
  }

  /** @return The nanosecond component of this {@link MCPeriod} */
  public int getNanos() {
    return this.duration.getNano();
  }

  @Override
  public String toString() {
    if (this.period == Period.ZERO) {
      return this.duration.toString();
    }
    if (this.duration == Duration.ZERO) {
      return this.period.toString();
    }
    return this.period.toString() + this.duration.toString().substring(1);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
        return true;
    }
    if (obj instanceof MCPeriod other) {
      return this.period.toTotalMonths() == other.period.toTotalMonths()
          && this.period.getDays() == other.period.getDays()
          && this.duration.equals(other.duration);
    }
    return false;
  }

}
