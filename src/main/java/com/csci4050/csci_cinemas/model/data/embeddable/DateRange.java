package com.csci4050.csci_cinemas.model.data.embeddable;

import com.csci4050.csci_cinemas.model.data.constraint.ValidDateRange;
import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import com.csci4050.csci_cinemas.model.util.iRange;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * An embeddable date range construct
 */
@ValidDateRange
@Embeddable
public class DateRange implements TemporalShiftable, iRange<LocalDate> {

    /**
     * The start of the date range. Must be before {@link #end}.
     */
    @Column(name = "start_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private LocalDate start;

    /**
     * The end of the date range. Must be after {@link #start}.
     */
    @Column(name = "end_date", nullable = false)
    private LocalDate end;

    /**
     * Instantiates an uninitialized {@code DateRange}.
     */
    public DateRange() {}

    /**
     * Instantiates a {@code DateRange}.
     *
     * @param start the start of the date range
     * @param end the end of the date range
     *
     * @throws IllegalArgumentException if {@code start} is not before {@code end}
     */
    public DateRange(LocalDate start, LocalDate end) throws IllegalArgumentException {
        if (start != null && end != null && !start.isBefore(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        this.start = start;
        this.end = end;
    }

    public LocalDate getStart() {
        return start;
    }

    public void setStart(LocalDate start) {
        this.start = start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public void setEnd(LocalDate end) {
        this.end = end;
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        Period period = Period.between(fromReference.toLocalDate(), toReference.toLocalDate());
        this.start = this.start.plus(period);
        this.end = this.end.plus(period);
    }

    @Override
    public boolean includes(LocalDate date) {
        return !(date.isBefore(this.start) || date.isAfter(this.end));
    }
}

