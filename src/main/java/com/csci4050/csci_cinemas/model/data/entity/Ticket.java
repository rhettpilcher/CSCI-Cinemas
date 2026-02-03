package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.embeddable.AgeGroup;
import com.csci4050.csci_cinemas.model.data.embeddable.SeatLocation;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * An assignment of a seat in a movie showing to a person as part of a booking
 */
@Entity
@Table(name="tickets")
public class Ticket extends BaseCsciCinemasEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticket_id")
    private long id;

    /**
     * The {@link Booking} that the ticket is a part of
     */
    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * The {@link AgeGroup} of the ticket holder
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgeGroup ageGroup;

    /**
     * The {@link SeatLocation} in the showing's auditorium that corresponds to the ticket
     */
    @Embedded
    private SeatLocation seat;

    /**
     * Instantiates an uninitialized {@code Ticket}
     */
    public Ticket() {}

    /**
     * Instantiates a {@code Ticket}.
     *
     * @param booking the {@link Booking} that the ticket is a part of
     * @param ageGroup the {@link AgeGroup} of the ticket holder
     * @param seat the {@link SeatLocation} in the showing's auditorium that corresponds to the
     *             ticket
     */
    public Ticket(Booking booking, AgeGroup ageGroup, SeatLocation seat) {
        this.booking = booking;
        this.ageGroup = ageGroup;
        this.seat = seat;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public AgeGroup getAgeGroup() {
        return ageGroup;
    }

    public void setAgeGroup(AgeGroup ageGroup) {
        this.ageGroup = ageGroup;
    }

    public SeatLocation getSeat() {
        return seat;
    }

    public void setSeat(SeatLocation seat) {
        this.seat = seat;
    }

    /**
     * Gets the label of the seat's location in the auditorium the ticket is for.
     *
     * @return the label of {@code this} {@code Ticket}'s {@code SeatLocation} in its corresponding
     * {@code Auditorium}
     */
    public String getSeatLabel() {
        Booking booking = getBooking();
        if (booking != null) {
            Showing showing = booking.getShowing();
            if (showing != null) {
                Auditorium auditorium = showing.getAuditorium();

                if (auditorium != null) {
                    return auditorium.getSeats()[seat.getSeatRow()][seat.getSeatCol()];
                }
            }
        }

        return "Unknown";
    }
}