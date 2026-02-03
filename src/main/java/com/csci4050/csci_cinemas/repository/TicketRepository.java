package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.entity.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Ticket} repository
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    @Query("SELECT t FROM Ticket t WHERE t.archived = false")
    List<Ticket> findAllUnarchived();

    @Query("SELECT t FROM Ticket t WHERE t.archived = true")
    List<Ticket> findAllArchived();

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.archived = false ")
    int countAllUnarchived();

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "JOIN t.booking b " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND t.archived = false"
    )
    int countAllWithin(@Param("timeRange") TimeRange timeRange);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "JOIN t.booking b " +
        "JOIN b.showing s " +
        "WHERE b.completed BETWEEN :#{#timeRange.start} AND :#{#timeRange.end} " +
        "AND s.movie.id = :movieId " +
        "AND t.archived = false"
    )
    int countAllWithinForMovie(
        @Param("timeRange") TimeRange timeRange, @Param("movieId") long movieId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.booking.showing.id = :showingId " +
        "AND t.archived = false"
    )
    int countAllForShowing(@Param("showingId") long showingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'CHILD' " +
        "AND t.archived = false"
    )
    int countAllChild();

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'CHILD' " +
        "AND t.booking.showing.movie.id = :movieId " +
        "AND t.archived = false"
    )
    int countAllChildForMovie(long movieId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'CHILD' " +
        "AND t.booking.showing.id = :showingId " +
        "AND t.archived = false"
    )
    int countAllChildForShowing(long showingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'ADULT' " +
        "AND t.archived = false"
    )
    int countAllAdult();

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'ADULT' " +
        "AND t.booking.showing.movie.id = :movieId " +
        "AND t.archived = false"
    )
    int countAllAdultForMovie(long movieId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'ADULT' " +
        "AND t.booking.showing.id = :showingId " +
        "AND t.archived = false"
    )
    int countAllAdultForShowing(long showingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'SENIOR' " +
        "AND t.archived = false"
    )
    int countAllSenior();

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'SENIOR' " +
        "AND t.booking.showing.movie.id = :movieId " +
        "AND t.archived = false"
    )
    int countAllSeniorForMovie(long movieId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'SENIOR' " +
        "AND t.booking.showing.id = :showingId " +
        "AND t.archived = false"
    )
    int countAllSeniorForShowing(long showingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'CHILD' " +
        "AND t.booking.id = :bookingId"
    )
    int countAllChildForBooking(long bookingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'ADULT' " +
        "AND t.booking.id = :bookingId"
    )
    int countAllAdultForBooking(long bookingId);

    @Query(
        "SELECT COUNT(t.id) FROM Ticket t " +
        "WHERE t.ageGroup = 'SENIOR' " +
        "AND t.booking.id = :bookingId"
    )
    int countAllSeniorForBooking(long bookingId);
}
