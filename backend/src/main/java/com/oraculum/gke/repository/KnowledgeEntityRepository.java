package com.oraculum.gke.repository;

import com.oraculum.gke.model.KnowledgeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KnowledgeEntityRepository extends JpaRepository<KnowledgeEntity, Long> {

    Optional<KnowledgeEntity> findByCanonicalSlug(String canonicalSlug);

    List<KnowledgeEntity> findByPrimaryNameIgnoreCase(String primaryName);

    long countByQualityStatus(String qualityStatus);

    long countByDataQualityScoreLessThan(double threshold);

    @Query("""
        SELECT DISTINCT e FROM KnowledgeEntity e
        LEFT JOIN FETCH e.category c
        LEFT JOIN FETCH e.subcategory sc
        WHERE (:q IS NULL OR :q = '' OR LOWER(e.primaryName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(e.shortDescription) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(e.associatedFranchise) LIKE LOWER(CONCAT('%', :q, '%'))
               OR EXISTS (SELECT a FROM EntityAlias a WHERE a.entity = e AND LOWER(a.aliasName) LIKE LOWER(CONCAT('%', :q, '%')))
               OR EXISTS (SELECT ext FROM ExternalIdentifier ext WHERE ext.entity = e AND LOWER(ext.externalId) LIKE LOWER(CONCAT('%', :q, '%'))))
          AND (:categorySlug IS NULL OR :categorySlug = '' OR c.slug = :categorySlug)
          AND (:qualityStatus IS NULL OR :qualityStatus = '' OR e.qualityStatus = :qualityStatus)
        ORDER BY e.dataQualityScore DESC, e.id DESC
    """)
    Page<KnowledgeEntity> unifiedSearch(
            @Param("q") String query,
            @Param("categorySlug") String categorySlug,
            @Param("qualityStatus") String qualityStatus,
            Pageable pageable
    );
}
