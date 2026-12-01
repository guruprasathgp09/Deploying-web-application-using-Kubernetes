package com.oraculum.gke.repository;

import com.oraculum.gke.model.IngestionJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngestionJobRepository extends JpaRepository<IngestionJob, Long> {
    List<IngestionJob> findTop20ByOrderByStartedAtDesc();
    long countByStatus(String status);
}
