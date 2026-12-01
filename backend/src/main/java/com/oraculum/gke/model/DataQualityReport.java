package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "data_quality_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataQualityReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_entities", nullable = false)
    @Builder.Default
    private long totalEntities = 0;

    @Column(name = "verified_entities", nullable = false)
    @Builder.Default
    private long verifiedEntities = 0;

    @Column(name = "enriched_entities", nullable = false)
    @Builder.Default
    private long enrichedEntities = 0;

    @Column(name = "needs_review_entities", nullable = false)
    @Builder.Default
    private long needsReviewEntities = 0;

    @Column(name = "missing_name_count", nullable = false)
    @Builder.Default
    private long missingNameCount = 0;

    @Column(name = "missing_source_count", nullable = false)
    @Builder.Default
    private long missingSourceCount = 0;

    @Column(name = "duplicate_suspects_count", nullable = false)
    @Builder.Default
    private long duplicateSuspectsCount = 0;

    @Column(name = "conflicting_attributes_count", nullable = false)
    @Builder.Default
    private long conflictingAttributesCount = 0;

    @Column(name = "broken_images_count", nullable = false)
    @Builder.Default
    private long brokenImagesCount = 0;

    @Column(name = "incomplete_attributes_count", nullable = false)
    @Builder.Default
    private long incompleteAttributesCount = 0;

    @Column(name = "average_quality_score", nullable = false)
    @Builder.Default
    private double averageQualityScore = 0.0;

    @Column(name = "generated_at", nullable = false)
    @Builder.Default
    private Instant generatedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.generatedAt == null) this.generatedAt = Instant.now();
    }
}
