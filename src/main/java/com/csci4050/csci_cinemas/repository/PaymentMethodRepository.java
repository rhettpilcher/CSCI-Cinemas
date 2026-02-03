package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link PaymentMethod} repository
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    @Query("SELECT p FROM PaymentMethod p WHERE p.archived = false")
    List<PaymentMethod> findAllUnarchived();

    @Query("SELECT p FROM PaymentMethod p WHERE p.archived = true")
    List<PaymentMethod> findAllArchived();

    @Query("SELECT p FROM PaymentMethod p WHERE p.cardholder.id = ?1 AND p.archived = false")
    List<PaymentMethod> findAllActiveForUser(long userId);
}
