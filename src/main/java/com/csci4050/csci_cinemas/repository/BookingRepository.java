package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Booking} repository
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.archived = false")
    List<Booking> findAllUnarchived();

    @Query("SELECT b FROM Booking b WHERE b.archived = true")
    List<Booking> findAllArchived();

    @Query("SELECT b FROM Booking b "
        + "WHERE b.purchaser.id = ?1 "
        + "AND b.archived = false ORDER BY b.completed DESC")
    List<Booking> findAllForUser(long purchaserId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.archived = false ")
    int countAllUnarchived();

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND b.archived = false"
    )
    int countAllWithin(@Param("timeRange") TimeRange timeRange);

    @Query(
        "SELECT b FROM Booking b " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND b.archived = false"
    )
    List<Booking> findAllWithin(@Param("timeRange") TimeRange timeRange);

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
        "JOIN b.showing s " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.movie.id = :movieId " +
        "AND b.archived = false"
    )
    int countAllWithinForMovie(@Param("timeRange") TimeRange timeRange, @Param("movieId") long movieId);

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
            "JOIN b.showing s " +
            "WHERE s.movie.id = :movieId " +
            "AND b.archived = false"
    )
    int countAllWithinForMovie(@Param("movieId") long movieId);

    @Query(
        "SELECT COUNT(b.id) FROM Booking b WHERE b.archived = false"
    )
    int countAllUnarchvied();

    @Query(
        "SELECT b FROM Booking b " +
        "JOIN b.showing s " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.movie.id = :movieId " +
        "AND b.archived = false"
    )
    List<Booking> findAllWithinForMovie(
        @Param("timeRange") TimeRange timeRange, @Param("movieId") long movieId);

    @Query(
        "SELECT b FROM Booking b " +
            "JOIN b.showing s " +
            "WHERE s.movie.id = :movieId " +
            "AND b.archived = false"
    )
    List<Booking> findAllWithinForMovie(@Param("movieId") long movieId);

    @Query(
        "SELECT b FROM Booking b " +
        "WHERE b.showing.id = :showingId " +
        "AND b.archived = false"
    )
    List<Booking> findAllForShowing(@Param("showingId") long showingId);

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
        "WHERE b.promotionUsed IS NOT null " +
        "AND b.archived = false"
    )
    int countAllUsingPromo();

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
        "WHERE b.promotionUsed.id = :promotionId " +
        "AND b.archived = false"
    )
    int countAllUsingPromo(@Param("promotionId") long promotionId);

    @Query(
        "SELECT b FROM Booking b " +
        "WHERE b.promotionUsed.id = :promotionId " +
        "AND b.archived = false"
    )
    List<Booking> findAllUsingPromo(@Param("promotionId") long promotionId);

    @Query(
        "SELECT COUNT(b.id) FROM Booking b " +
        "WHERE b.showing.id = :showingId "+
        "AND b.archived = false"
    )
    int countAllForShowing(@Param("showingId") long showingId);
}
