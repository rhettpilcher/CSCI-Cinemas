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
import java.util.Random;

/**
 * A verification request record
 */
@Entity
@Table(name = "user_verifications")
public class UserVerification implements TemporalShiftable {

    /**
     * The length of user verification codes.
     */
    private static final int VERIFICATION_CODE_LENGTH = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "user_verification_id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private User subject;

    @Column(nullable = false)
    private Instant created;

    @Column(nullable = false)
    private boolean completed = false;

    @Column(nullable = false)
    private String code;

    /**
     * Instantiates an uninitialized {@code UserVerification}
     */
    public UserVerification() {
        this.created = Instant.now();
        this.code = generateVerificationCode(VERIFICATION_CODE_LENGTH);
    }

    /**
     * Instantiates a {@code UserVerification} for the {@code subject}
     * @param subject the {@link User} the verification is for
     */
    public UserVerification(User subject) {
        this.subject = subject;
        this.code = generateVerificationCode(VERIFICATION_CODE_LENGTH);
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        long seconds = fromReference.until(toReference, ChronoUnit.SECONDS);
        this.created = this.created.plus(seconds, ChronoUnit.SECONDS);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getSubject() {
        return subject;
    }

    public void setSubject(User subject) {
        this.subject = subject;
    }

    public Instant getCreated() {
        return created;
    }

    public void setCreated(Instant created) {
        this.created = created;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Generates a random alphanumeric verification code of the desired {@code length}.
     *
     * @param length the length of the verification code to generate
     * @return a random, alphanumeric, all-caps verification code of length {@code length}
     */
    private static String generateVerificationCode(int length) {
        Random rand = new Random();
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String nums = "0123456789";
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < length; i++) {
            // Ensure an even distribution of letters and numbers
            int charOrNum = rand.nextInt(2);
            if (charOrNum == 0) {
                code.append(letters.charAt(rand.nextInt(letters.length())));
            } else {
                code.append(nums.charAt(rand.nextInt(nums.length())));
            }
        }

        return code.toString();
    }

    @PrePersist
    private void onPersist() {
        if (this.created == null) {
            this.created = Instant.now();
        }
    }
}
