package com.oraculum.repository;

import com.oraculum.model.CandidateSubmission;
import com.oraculum.model.ModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidateSubmissionRepository extends JpaRepository<CandidateSubmission, Long> {

    @Query("SELECT cs FROM CandidateSubmission cs JOIN FETCH cs.category WHERE (:status IS NULL OR cs.status = :status) ORDER BY cs.createdAt DESC")
    List<CandidateSubmission> findAllFilterByStatus(@Param("status") ModerationStatus status);

    long countByStatus(ModerationStatus status);

    boolean existsByNameIgnoreCaseAndStatus(String name, ModerationStatus status);
}
