package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.Movie;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Movie} repository
 */
@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Query("SELECT m FROM Movie m WHERE m.archived = false")
    List<Movie> findAllUnarchived();

    @Query("SELECT m FROM Movie m JOIN m.showings s WHERE s.showtime.start >= CURRENT_TIME "
        + "AND m.archived = false")
    List<Movie> findAllUpcoming();

    @Query("SELECT m FROM Movie m WHERE m.archived = true")
    List<Movie> findAllArchived();

    @Query(value = "SELECT DISTINCT m.* FROM movies m "
        + "JOIN showings s ON m.movie_id = s.movie_id "
        + "WHERE s.start_time >= CURTIME() "
        + "AND s.start_time < DATE_ADD(CURDATE(), INTERVAL 3 DAY) "
        + "AND m.archived = false",
        nativeQuery = true)
    List<Movie> findNowPlaying();

    @Query(value = "SELECT DISTINCT m.* FROM movies m "
        + "JOIN showings s ON m.movie_id = s.movie_id "
        + "WHERE s.start_time >= DATE_ADD(CURDATE(), INTERVAL 3 DAY) "
        + "AND m.archived = false "
        + "AND NOT EXISTS ("
        + "SELECT 1 "
        + "FROM showings s2 "
        + "WHERE s2.movie_id = m.movie_id "
        + "AND s2.start_time < DATE_ADD(CURDATE(), INTERVAL 3 DAY) "
        + ")",
        nativeQuery = true)
    List<Movie> findComingSoon();
}
