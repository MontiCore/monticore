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
    MCPeriod normalThis = this.normalizedMax();
    MCPeriod normalOther = other.normalizedMin();

    if (this.lessEqual(normalOther)) {
      return normalThis.period.toTotalMonths() < normalOther.period.toTotalMonths()
          || normalThis.period.getDays() < normalOther.period.getDays()
          || normalThis.duration.toSeconds() < normalOther.duration.toSeconds();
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
    MCPeriod normalThis = this.normalizedMax();
    MCPeriod normalOther = other.normalizedMin();

    return normalThis.period.toTotalMonths() <= normalOther.period.toTotalMonths()
        && normalThis.period.getDays() <= normalOther.period.getDays()
        && normalThis.duration.toSeconds() <= normalOther.duration.toSeconds();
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
    MCPeriod normalThis = this.normalizedMin();
    MCPeriod normalOther = other.normalizedMax();

    if (this.greaterEqual(normalOther)) {
      return (normalThis.period.toTotalMonths() > normalOther.period.toTotalMonths()
          || normalThis.period.getDays() > normalOther.period.getDays()
          || normalThis.duration.toSeconds() > normalOther.duration.toSeconds());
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
    MCPeriod normalThis = this.normalizedMin();
    MCPeriod normalOther = other.normalizedMax();

    return normalThis.period.toTotalMonths() >= normalOther.period.toTotalMonths()
        && normalThis.period.getDays() >= normalOther.period.getDays()
        && normalThis.duration.toSeconds() >= normalOther.duration.toSeconds();
  }

  /**
   * Converts the amount of hours in this {@link MCPeriod} to days (each 25h long)
   * and the amount of days to months (each 31 days long). <br>
   * The result of the conversion is {@code this}, increased by the minimum amount of days stored
   * in the {@link Duration} part, and the minimum amount of months stored in the {@link Period} part.
   *
   * @return An {@link MCPeriod} instance with hours converted to days and days converted to months
   */
  protected MCPeriod normalizedMin() {
    long extraDays = this.duration.dividedBy(Duration.ofHours(25)); // amount of 25h days in Duration
    Duration remainder = this.duration.minusHours(extraDays * 25); // hours - converted days
    int days = (int) extraDays + this.period.getDays(); // Duration days + Period days
    int months = (days / 31) + this.period.getMonths(); // turn 31 days into 1 month
    days %= 31; // reduce days by number of 31-day months

    return new MCPeriod(Period.of(this.period.getYears(), months, days), remainder);
  }

  /**
   * Converts the amount of hours in this {@link MCPeriod} to days (each 23h long)
   * and the amount of days to months (each 28 days long). <br>
   * The result of the conversion is {@code this}, increased by the maximum amount of days stored
   * in the {@link Duration} part, and the maximum amount of months stored in the {@link Period} part.
   *
   * @return An {@link MCPeriod} instance with hours converted to days and days converted to months
   */
  protected MCPeriod normalizedMax() {
    long extraDays = this.duration.dividedBy(Duration.ofHours(23)); // amount of 23h days in Duration
    Duration remainder = this.duration.minusHours(extraDays * 23); // hours - converted days
    int days = (int) extraDays + this.period.getDays(); // Duration days + Period days
    int months = (days / 28) + this.period.getMonths(); // turn 28 days into 1 month
    days %= 28; // reduce days by number of 28-day months

    return new MCPeriod(Period.of(this.period.getYears(), months, days), remainder);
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

  /** @return The second" component of this {@link MCPeriod} */
  public int getSeconds() {
    return (int) this.duration.getSeconds();
  }

  /** @return The nanosecond component of this {@link MCPeriod} */
  public int getNanos() {
    return (int) this.duration.getNano();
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
