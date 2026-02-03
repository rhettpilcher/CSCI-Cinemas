package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.converter.String2dArrayConverter;
import com.csci4050.csci_cinemas.model.data.embeddable.SeatLocation;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.hibernate.validator.constraints.Length;

/**
 * A single theater room/auditorium in the building
 */
@Entity
@Table(name = "auditoriums")
public class Auditorium extends BaseCsciCinemasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auditorium_id")
    private long id;

    /**
     * The name or label of the auditorium in the theater
     */
    @Length(min = 1, max = 64)
    @Column(nullable = false)
    private String name;

    /**
     * A 2D array of seat names/labels, {@code rows[cols[]]}, with {@code row[0]} closest to the
     * screen and {@code col[0]} furthest to the left, when facing the screen
     */
    @Convert(converter = String2dArrayConverter.class)
    @Column(columnDefinition = "json", nullable = false)
    private String[][] seats;

    /**
     * The {@link Showing}s the {@code Auditorium} has/will be hosting, in ascending order to the
     * future
     */
    @OneToMany(mappedBy = "auditorium")
    private List<Showing> showings;

    /**
     * The maximum capacity of the theater, calculated by the number of non-null entries in the
     * {@link #seats} array.
     */
    @Min(1)
    private int capacity;

    /**
     * Whether the auditorium is currently available for showings.
     */
    @Column(nullable = false)
    private boolean available = true;

    /**
     * Instantiates an uninitialized {@code Auditorium}
     */
    public Auditorium() {}

    /**
     * Instantiates an {@code Auditorium}.
     *
     * @param seats a 2D array of seat names, {@code rows[cols[]]}, with {@code row[0]} closest to
     *              the screen and {@code col[0]} furthest to the left, when facing the screen
     * @param name the name of the auditorium
     */
    public Auditorium(String[][] seats, String name, boolean available) {
        this.seats = seats;
        this.name = name;
        this.available = available;

        // Count the number of seats in the auditorium, since the array isn't always rectilinear
        this.setSeats(seats);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String[][] getSeats() {
        return seats;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setSeats(String[][] seats) {
        this.seats = seats;

        int slotsWithSeats = 0;
        for (String[] row : seats) {
            for (String col : row) {
                if (col != null && !col.isEmpty()) {
                    slotsWithSeats++;
                }
            }
        }
        this.capacity = slotsWithSeats;
    }

    public List<Showing> getShowings() {
        return showings;
    }

    public void setShowings(List<Showing> showings) {
        this.showings = showings;
    }

    /**
     * Gets the location of the seat with label {@code label} in the auditorium, if a seat with
     * said label exists.
     *
     * @param label the label of the seat to determine the location of
     * @return the location of the seat in the auditorium
     * @throws IllegalStateException if a seat with the given {@code label} doesn't exist in the
     * auditorium
     */
    public SeatLocation getSeatLocation(String label) throws IllegalStateException {
        // Locate the seat through a linear search
        for (int row = 0; row < seats.length; row++) {
            for (int col = 0; col < seats[row].length; col++) {
                if (seats[row][col].equals(label)) {
                    return new SeatLocation(row, col);
                }
            }
        }

        throw new IllegalArgumentException("A seat with label " + label +
            " does not exist in the auditorium");
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
