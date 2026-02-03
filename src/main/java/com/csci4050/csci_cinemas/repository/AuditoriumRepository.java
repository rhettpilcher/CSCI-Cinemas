package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Auditorium} repository
 */
@Repository
public interface AuditoriumRepository extends JpaRepository<Auditorium, Long> {

    /**
     * Finds all {@code Auditorium}s with a capacity greater than or equal to the provided
     * {@code capacity} and lists them in ascending order of capacity.
     *
     * @param capacity the minimum capacity of {@code Auditorium}s to return
     * @return all {@code Auditorium}s with a capacity GTE to {@code capacity} in ascending order
     * of capacity
     */
    @Query("SELECT a FROM Auditorium a WHERE a.capacity >= ?1 AND a.archived = false "
        + "ORDER BY a.capacity ASC")
    Set<Auditorium> findByCapacityGte(int capacity);

    @Query("SELECT a FROM Auditorium a WHERE LOWER(a.name) = LOWER(?1)")
    Auditorium findByName(String name);

    @Query("SELECT a FROM Auditorium a WHERE a.archived = false")
    List<Auditorium> findAllUnarchived();

    @Query("SELECT a FROM Auditorium a WHERE a.archived = true")
    List<Auditorium> findAllArchived();

    @Query("SELECT a FROM Auditorium a WHERE a.archived = false AND a.available = true")
    List<Auditorium> findAllAvailable();

    @Query("SELECT COUNT(a.id) FROM Auditorium a WHERE a.archived = false ")
    int countAllUnarchived();

    boolean existsByNameIsIgnoreCase(String name);
}
