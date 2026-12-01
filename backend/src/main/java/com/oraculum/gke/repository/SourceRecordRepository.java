package com.oraculum.gke.repository;

import com.oraculum.gke.model.SourceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SourceRecordRepository extends JpaRepository<SourceRecord, Long> {
    @Query("SELECT sr FROM SourceRecord sr JOIN FETCH sr.source WHERE sr.entity.id = :entityId ORDER BY sr.fetchedAt DESC")
    List<SourceRecord> findByEntityIdWithSource(@Param("entityId") Long entityId);
}
