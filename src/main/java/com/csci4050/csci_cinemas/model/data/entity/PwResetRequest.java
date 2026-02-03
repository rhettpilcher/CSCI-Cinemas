package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * A password reset request record
 */
@Entity
@Table(name = "pw_reset_requests")
public class PwResetRequest implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String resetToken;

    @ManyToOne
    @JoinColumn(name = "target_id", nullable = false)
    private User target;

    @Column(nullable = false)
    private Instant created;

    @Column(nullable = false)
    private boolean completed = false;

    /**
     * Instantiates an uninitialized {@code PwResetRequest}
     */
    public PwResetRequest() {}

    /**
     * Instantiates a {@code PwResetRequest} for the {@code target}
     * @param target the {@link User} the password reset is for
     */
    public PwResetRequest(User target) {
        this.target = target;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public User getTarget() {
        return target;
    }

    public void setTarget(User target) {
        this.target = target;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Instant getCreated() {
        return created;
    }

    public void setCreated(Instant created) {
        this.created = created;
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        long seconds = fromReference.until(toReference, ChronoUnit.SECONDS);
        this.created = this.created.plus(seconds, ChronoUnit.SECONDS);
    }

    @PrePersist
    private void onPersist() {
        if (this.created == null) {
            this.created = Instant.now();
        }
    }
}
