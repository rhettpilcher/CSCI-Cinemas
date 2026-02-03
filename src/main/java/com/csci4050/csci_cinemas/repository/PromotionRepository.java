package com.csci4050.csci_cinemas.repository;

import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Persisted {@link Promotion} repository
 */
@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    @Query("SELECT p FROM Promotion p WHERE p.archived = false")
    List<Promotion> findAllUnarchived();

    @Query("SELECT p FROM Promotion p WHERE p.archived = true")
    List<Promotion> findAllArchived();

    @Query("SELECT p FROM Promotion p WHERE p.promoCode = :promoCode")
    Optional<Promotion> findByPromoCode(String promoCode);

    @Query("SELECT p FROM Promotion p WHERE p.archived = false AND p.movie.id = :movieId")
    List<Promotion> findAllUnarchivedFor(@Param("movieId") long movieId);
}
