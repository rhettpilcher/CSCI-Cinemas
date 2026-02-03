package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.PwResetRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link PwResetRequest} repository
 */
@Repository
public interface PwResetRequestRepository extends JpaRepository<PwResetRequest, String> {
    @Query("SELECT p FROM PwResetRequest p WHERE p.resetToken = ?1")
    Optional<PwResetRequest> findByResetToken(String resetToken);

    // TODO make this use time ranges with an extra param so only relevant records are found
    @Query("SELECT p FROM PwResetRequest p WHERE p.target.id = ?1 ORDER BY p.created DESC")
    List<PwResetRequest> findLatestForTarget(long targetId);
}
