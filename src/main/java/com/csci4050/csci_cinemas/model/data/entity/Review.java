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
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;
import org.springframework.lang.Nullable;

/**
 * A user-created review of a film
 */
@Entity
@Table(name = "reviews")
public class Review extends BaseCsciCinemasEntity implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private long id;

    /**
     * The {@link Movie} the review is about
     */
    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * The {@link User} who wrote the review
     */
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    /**
     * The 1-5, numerical rating of the movie
     */
    @Range(min = 1, max = 5)
    @Column(nullable = false)
    private float rating;

    /**
     * The review's text
     */
    @Length(max = 512)
    private String text;

    /**
     * The instant the review was created
     */
    @Column(nullable = false)
    private Instant created;

    /**
     * Instantiates an uninitialized {@code Review}.
     */
    public Review() {}

    /**
     * Instantiates a {@code Review}.
     *
     * @param movie the {@link Movie} the review is about
     * @param author the {@link User} who wrote the review
     * @param rating the 1-5, numerical rating of the movie
     * @param text the review's text
     */
    public Review(Movie movie, User author, float rating, String text) {
        this.movie = movie;
        this.author = author;
        this.rating = rating;
        this.text = text;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getCreated() {
        return created;
    }

    public void setCreated(Instant created) {
        this.created = created;
    }

    /**
     * Updates {@code this} {@code Review} with the provided details.
     *
     * @param rating if provided, the new rating for {@code this} {@code Review} to use
     * @param text if provided, the new review text for {@code this} {@code Review} to use
     */
    public void update(@Nullable Float rating, @Nullable String text) {
        if (rating != null) {
            this.setRating(rating);
        }

        if (text != null) {
            this.setText(text);
        }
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
