package com.oraculum.repository;

import com.oraculum.model.CandidateAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CandidateAttributeRepository extends JpaRepository<CandidateAttribute, Long> {

    @Query("SELECT ca FROM CandidateAttribute ca JOIN FETCH ca.attribute WHERE ca.candidate.id IN :candidateIds")
    List<CandidateAttribute> findByCandidateIdsWithAttribute(@Param("candidateIds") Collection<Long> candidateIds);

    @Query("SELECT ca FROM CandidateAttribute ca JOIN FETCH ca.attribute WHERE ca.candidate.id = :candidateId")
    List<CandidateAttribute> findByCandidateIdWithAttribute(@Param("candidateId") Long candidateId);

    Optional<CandidateAttribute> findByCandidateIdAndAttributeId(Long candidateId, Long attributeId);
}
