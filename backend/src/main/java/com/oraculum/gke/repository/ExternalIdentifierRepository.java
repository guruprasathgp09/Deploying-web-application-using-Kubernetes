package com.oraculum.gke.repository;

import com.oraculum.gke.model.ExternalIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExternalIdentifierRepository extends JpaRepository<ExternalIdentifier, Long> {

    @Query("SELECT ext FROM ExternalIdentifier ext JOIN FETCH ext.entity WHERE ext.sourceCode = :sourceCode AND ext.externalId = :externalId")
    Optional<ExternalIdentifier> findBySourceCodeAndExternalId(@Param("sourceCode") String sourceCode, @Param("externalId") String externalId);

    List<ExternalIdentifier> findByEntityId(Long entityId);

    @Query("SELECT ext.sourceCode, COUNT(ext) FROM ExternalIdentifier ext GROUP BY ext.sourceCode")
    List<Object[]> countGroupBySourceCode();
}
