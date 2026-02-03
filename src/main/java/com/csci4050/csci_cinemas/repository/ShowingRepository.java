package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Showing} repository
 */
@Repository
public interface ShowingRepository extends JpaRepository<Showing, Long> {
    @Query("SELECT s FROM Showing s WHERE s.archived = false")
    List<Showing> findAllUnarchived();

    @Query("SELECT s FROM Showing s WHERE s.archived = true")
    List<Showing> findAllArchived();

    @Query("SELECT s FROM Showing s WHERE s.auditorium.id = ?1 AND s.archived = false")
    List<Showing> findAllIn(long auditoriumId);

    @Query(
        "SELECT COUNT(s.id) FROM Showing s WHERE s.archived = false")
    int countAllUnarchived();

    @Query(
        "SELECT COUNT(s.id) FROM Showing s " +
        "WHERE s.movie.id = :movieId " +
        "AND s.archived = false"
    )
    int countAllFor(long movieId);

    @Query(
        "SELECT COUNT(s.id) FROM Showing s " +
        "WHERE s.movie.id = :movieId " +
        "AND s.showtime.start BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.archived = false"
    )
    int countAllForWithin(
        @Param("movieId") long movieId, @Param("timeRange") TimeRange timeRange);

    @Query(
        "SELECT s FROM Showing s " +
        "WHERE s.showtime.start BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.archived = false"
    )
    List<Showing> findAllWithin(@Param("timeRange") TimeRange timeRange);

    @Query(
        "SELECT s FROM Showing s " +
        "WHERE s.showtime.start BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.movie.id = :movieId " +
        "AND s.archived = false"
    )
    List<Showing> findAllWithinFor(
        @Param("timeRange") TimeRange timeRange, @Param("movieId") long movieId);

    @Query(
        "SELECT s FROM Showing s " +
            "WHERE s.movie.id = :movieId " +
            "AND s.archived = false"
    )
    List<Showing> findAllFor(@Param("movieId") long movieId);

    @Query(
        "SELECT s FROM Showing s " +
        "WHERE s.showtime.start BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "OR s.showtime.end BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.auditorium.id = :auditoriumId " +
        "AND s.archived = false"
    )
    List<Showing> findAllConflictingFor(
        @Param("timeRange") TimeRange timeRange, @Param("auditoriumId") long auditorium);
}
