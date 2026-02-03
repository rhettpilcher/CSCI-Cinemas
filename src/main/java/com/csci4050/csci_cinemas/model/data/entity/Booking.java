package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/**
 * A single, completed purchase of tickets for a single movie showing
 */
@Entity
@Table(name = "bookings")
public class Booking extends BaseCsciCinemasEntity implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private long id;

    /**
     * The {@link Showing} that {@code this} booking is for
     */
    @ManyToOne
    @JoinColumn(name = "showing_id", nullable = false)
    private Showing showing;

    /**
     * The {@link PaymentMethod} used to complete the purchase of {@code this} booking
     */
    @ManyToOne
    @JoinColumn(name = "payment_method_id", nullable = false)
    private PaymentMethod paymentMethod;

    /**
     * The {@link User} who purchased {@code this} booking
     */
    @ManyToOne
    @JoinColumn(name = "purchaser_id", nullable = false)
    private User purchaser;

    /**
     * The {@link Instant} that {@code this} booking's transaction was completed
     */
    @Column(nullable = false)
    private Instant completed;

    /**
     * The {@link Promotion} used when purchasing {@code this} booking, if any
     */
    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotionUsed;

    /**
     * The {@link Ticket}s that {@code this} booking includes
     */
    @OneToMany(mappedBy = "booking")
    private Set<Ticket> tickets;

    /**
     * Instantiates an uninitialized {@code Booking}
     */
    public Booking() {}

    /**
     * Instantiates a {@code Booking}.
     *
     * @param showing the {@link Showing} that the booking is for
     * @param paymentMethod the {@link PaymentMethod} used to purchase the booking
     * @param purchaser the {@link User} who purchased the booking
     * @param promotionUsed the {@link Promotion} used when purchasing the booking, if any
     */
    public Booking(Showing showing, PaymentMethod paymentMethod, User purchaser,
        Promotion promotionUsed) {
        this.showing = showing;
        this.paymentMethod = paymentMethod;
        this.purchaser = purchaser;
        this.promotionUsed = promotionUsed;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Showing getShowing() {
        return showing;
    }

    public void setShowing(Showing showing) {
        this.showing = showing;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public User getPurchaser() {
        return purchaser;
    }

    public void setPurchaser(User purchaser) {
        this.purchaser = purchaser;
    }

    public Instant getCompleted() {
        return completed;
    }

    public void setCompleted(Instant completed) {
        this.completed = completed;
    }

    public Promotion getPromotionUsed() {
        return promotionUsed;
    }

    /**
     * Determines whether a promotion was used for the booking.
     * @return {@code true} if a promotion was used for the booking, else {@code false}
     */
    public boolean wasPromotionUsed() {
        return promotionUsed != null && promotionUsed.getId() != 0;
    }

    public void setPromotionUsed(Promotion promotionUsed) {
        // Nullify the uninitialized Promotion objects that Jackson creates if no Promotion is
        // specified in the JSON being deserialized
        if (promotionUsed != null && promotionUsed.getId() == 0 && promotionUsed.getPromoCode() == null) {
            this.promotionUsed = null;
        } else {
            this.promotionUsed = promotionUsed;
        }
    }

    public Set<Ticket> getTickets() {
        return tickets;
    }

    public void setTickets(Set<Ticket> tickets) {
        this.tickets = tickets;
    }

    /**
     * Gets the transaction's timestamp in the format {@code L/d/y at hh:mma}.
     * @return {@code this} {@code Booking}'s transaction/completed timestamp in the format
     * {@code L/d/y at hh:mma}
     */
    public String getFmtdTransactionTimestamp() {
        DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("MM/dd/yy 'at' hh:mma");
        LocalDateTime ldt = LocalDateTime.ofInstant(
            getCompleted(), ZoneId.of("America/New_York"));
        return ldt.format(dtFormatter);
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        long seconds = fromReference.until(toReference, ChronoUnit.SECONDS);
        this.completed = this.completed.plus(seconds, ChronoUnit.SECONDS);
    }

    @PrePersist
    private void onPersist() {
        if (this.completed == null) {
            this.completed = Instant.now();
        }
    }
}
