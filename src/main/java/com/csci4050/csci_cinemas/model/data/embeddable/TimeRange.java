package com.csci4050.csci_cinemas.model.data.embeddable;

import com.csci4050.csci_cinemas.model.data.constraint.ValidTimeRange;
import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import com.csci4050.csci_cinemas.model.util.iRange;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;

/**
 * An embeddable time range construct
 */
@ValidTimeRange
@Embeddable
public class TimeRange implements TemporalShiftable, iRange<Instant> {

    /**
     * The start of the time range. Must be before {@link #end}.
     */
    @GenericField(name = "start")
    @Column(name = "start_time", nullable = false)
    private Instant start;

    /**
     * The end of the time range. Must be before {@link #start}.
     */
    @Column(name = "end_time", nullable = false)
    private Instant end;

    /**
     * Instantiates an uninitialized {@code TimeRange}.
     */
    public TimeRange() {}

    /**
     * Instantiates a {@code TimeRange}.
     *
     * @param start the start of the time range
     * @param end the end of the time range
     *
     * @throws IllegalStateException if {@code start} is not before {@code end}
     */
    public TimeRange(Instant start, Instant end) {
        if (start != null && end != null && !start.isBefore(end)) {
            throw new IllegalStateException("Start time must be before end time");
        }

        this.start = start;
        this.end = end;
    }

    public Instant getStart() {
        return start;
    }

    public void setStart(Instant start) {
        this.start = start;
    }

    public Instant getEnd() {
        return end;
    }

    public void setEnd(Instant end) {
        this.end = end;
    }


    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        long seconds = fromReference.until(toReference, ChronoUnit.SECONDS);
        this.start = this.start.plus(seconds, ChronoUnit.SECONDS);
        this.end = this.end.plus(seconds, ChronoUnit.SECONDS);
    }

    /**
     * Gets a {@code TimeRange} from (theoretically) -inf to the current instant
     * @return a {@code TimeRange} between -inf and the current instant
     */
    public static TimeRange beforeNow() {
        return new TimeRange(Instant.MIN, Instant.now());
    }

    /**
     * Gets a {@code TimeRange} from the current instant to (theoretically) +inf
     * @return a {@code TimeRange} from the current instant to (theoretically) +inf
     */
    public static TimeRange afterNow() {
        return new TimeRange(Instant.now(), Instant.MAX);
    }

    /**
     * Gets a {@code TimeRange} from the start of the year until the current instant.
     * @return a {@code TimeRange} from the start of the current year until now
     */
    public static TimeRange thisYear() {
        ZoneId zone = ZoneId.of("America/New_York");
        LocalDate today = LocalDate.now(zone);
        LocalDate firstDayOfYear = today.with(TemporalAdjusters.firstDayOfYear());
        Instant startOfYearInstant = firstDayOfYear.atStartOfDay(zone).toInstant();
        LocalDate lastDayOfYear = today.with(TemporalAdjusters.lastDayOfYear());
        Instant endOfYearInstant = lastDayOfYear.atStartOfDay(zone).toInstant();
        return new TimeRange(startOfYearInstant, endOfYearInstant);
    }

    /**
     * Gets a {@code TimeRange} from (theoretically) -int to +inf
     * @return a {@code TimeRange} from (theoretically) -int to +inf
     */
    public static TimeRange allTime() {
        return new TimeRange(Instant.MIN, Instant.MAX);
    }

    @Override
    public boolean includes(Instant instant) {
        return !(instant.isBefore(this.start) || instant.isAfter(this.end));
    }
}
