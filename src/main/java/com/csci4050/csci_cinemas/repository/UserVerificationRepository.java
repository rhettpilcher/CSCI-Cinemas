package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.UserVerification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link UserVerification} repository
 */
@Repository
public interface UserVerificationRepository extends JpaRepository<UserVerification, Long> {
    Optional<UserVerification> findByCodeIsIgnoreCase(String code);

    @Query("SELECT u FROM UserVerification u WHERE u.subject.id = ?1 ORDER BY u.created DESC")
    List<UserVerification> findLatestForSubject(long subjectId);
}
