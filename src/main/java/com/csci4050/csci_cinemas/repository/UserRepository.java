package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link User} repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("SELECT u FROM User u WHERE u.archived = false")
    List<User> findAllUnarchived();

    @Query("SELECT u FROM User u WHERE u.archived = true")
    List<User> findAllArchived();

    @Query("SELECT u FROM User u WHERE u.suspended = false")
    List<User> findAllNotSuspended();

    @Query("SELECT u FROM User u WHERE u.suspended = true")
    List<User> findAllSuspended();

    @Query("SELECT COUNT(u.id) FROM User u")
    int countAll();

    @Query(
        "SELECT u.emailAddress FROM User u " +
        "WHERE u.enrolledInPromos = true " +
        "AND u.suspended = false " +
        "AND u.archived = false"
    )
    List<String> findAllPromoSubscriberEmails();

    Optional<User> findByEmailAddress(String emailAddress);
}
