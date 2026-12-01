package com.oraculum.gke.repository;

import com.oraculum.gke.model.SourceProvenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SourceProvenanceRepository extends JpaRepository<SourceProvenance, Long> {
    List<SourceProvenance> findByEntityIdOrderByRecordedAtDesc(Long entityId);
    List<SourceProvenance> findByEntityIdAndFieldName(Long entityId, String fieldName);
    long countByConflictingTrue();
}
