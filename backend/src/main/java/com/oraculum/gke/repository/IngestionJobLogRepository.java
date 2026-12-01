package com.oraculum.gke.repository;

import com.oraculum.gke.model.IngestionJobLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngestionJobLogRepository extends JpaRepository<IngestionJobLog, Long> {
    List<IngestionJobLog> findTop50ByJobIdOrderByCreatedAtDesc(Long jobId);
    List<IngestionJobLog> findTop50ByOrderByCreatedAtDesc();
}
