package com.csci4050.csci_cinemas.model.data.embeddable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;

/**
 * The location of a seat in an auditorium/theater
 */
@Embeddable
public class SeatLocation {

    /**
     * Non-negative row of a specific seat in an auditorium. {@code 0} is closet to the screen,
     * with higher values further back.
     */
    @Column(name = "seat_row", nullable = false)
    @Min(0)
    private int seatRow;

    /**
     * Non-negative column of a specific seat in an auditorium. {@code 0} is furthest to the left
     * of the screen when facing it, with higher values further to the right.
     */
    @Column(name = "seat_col", nullable = false)
    @Min(0)
    private int seatCol;

    /**
     * Instantiates an uninitialized {@code SeatLocation}.
     */
    public SeatLocation() {}

    /**
     * Instantiates a {@code SeatLocation}.
     *
     * @param seatRow the row of the seat in the auditorium, with {@code 0} closest to the screen
     * @param seatCol the column of the seat in the auditorium, with {@code 0} furthest to the left
     *                of the screen when facing it
     *
     * @throws IllegalArgumentException if {@code seatRow} or {@code seatCol} are below {@code 0}
     */
    public SeatLocation(int seatRow, int seatCol) {
        if (seatRow < 0 || seatCol < 0) {
            throw new IllegalArgumentException("Seat coordinates (Row " + seatRow + ", Column " +
                seatCol + ") contain a negative value");
        }

        this.seatRow = seatRow;
        this.seatCol = seatCol;
    }

    public int getSeatRow() {
        return seatRow;
    }

    public void setSeatRow(int seatRow) {
        this.seatRow = seatRow;
    }

    public int getSeatCol() {
        return seatCol;
    }

    public void setSeatCol(int seatCol) {
        this.seatCol = seatCol;
    }
}