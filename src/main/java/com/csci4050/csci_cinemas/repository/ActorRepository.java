package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.Actor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Actor} repository
 */
@Repository
public interface ActorRepository extends JpaRepository<Actor, Long> {
    @Query("SELECT a FROM Actor a WHERE a.name = ?1")
    Optional<Actor> findByName(String name);
}
