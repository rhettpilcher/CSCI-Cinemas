package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Review} repository
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("SELECT r FROM Review r WHERE r.archived = false")
    List<Review> findAllUnarchived();

    @Query("SELECT r FROM Review r WHERE r.archived = true")
    List<Review> findAllArchived();

    @Query("SELECT r FROM Review r WHERE r.movie.id = ?1 AND r.archived = false")
    List<Review> findAllForMovie(long movieId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.movie.id = ?1 AND r.archived = false")
    int countAllForMovie(long movieId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.movie.id = ?1 AND r.archived = false")
    float avgRatingForMovie(long movieId);

    @Query("SELECT r FROM Review r WHERE r.movie.id = ?1 AND r.archived = false AND r.author.id = ?2")
    Optional<Review> findUserReviewFor(long movieId, long userId);

    @Query("SELECT r FROM Review r WHERE r.movie.id = ?1 AND r.archived = false AND r.author.id != ?2")
    List<Review> findAllOtherReviewsFor(long movieId, long userId);
}
