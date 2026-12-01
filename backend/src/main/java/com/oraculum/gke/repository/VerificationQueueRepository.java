package com.oraculum.gke.repository;

import com.oraculum.gke.model.VerificationQueueItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VerificationQueueRepository extends JpaRepository<VerificationQueueItem, Long> {
    @Query("SELECT vq FROM VerificationQueueItem vq JOIN FETCH vq.entity WHERE vq.status = :status ORDER BY vq.createdAt DESC")
    List<VerificationQueueItem> findByStatusWithEntity(String status);
    long countByStatus(String status);
}
