package com.oraculum.gke.repository;

import com.oraculum.gke.model.EntityDuplicate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EntityDuplicateRepository extends JpaRepository<EntityDuplicate, Long> {
    @Query("SELECT ed FROM EntityDuplicate ed JOIN FETCH ed.entityA JOIN FETCH ed.entityB WHERE ed.status = :status ORDER BY ed.similarityScore DESC")
    List<EntityDuplicate> findByStatusWithEntities(String status);
    long countByStatus(String status);
}
