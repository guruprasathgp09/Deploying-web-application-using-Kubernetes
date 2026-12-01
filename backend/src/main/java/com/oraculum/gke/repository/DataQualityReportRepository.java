package com.oraculum.gke.repository;

import com.oraculum.gke.model.DataQualityReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DataQualityReportRepository extends JpaRepository<DataQualityReport, Long> {
    Optional<DataQualityReport> findFirstByOrderByGeneratedAtDesc();
}
