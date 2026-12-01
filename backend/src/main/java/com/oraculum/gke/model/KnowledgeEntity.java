package com.oraculum.gke.model;

import com.oraculum.model.Candidate;
import com.oraculum.model.Category;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "entities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowledgeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "canonical_slug", nullable = false, unique = true, length = 180)
    private String canonicalSlug;

    @Column(name = "primary_name", nullable = false, length = 200)
    private String primaryName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subcategory_id")
    private Subcategory subcategory;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    @Column(name = "short_description", nullable = false, length = 500)
    private String shortDescription;

    @Column(name = "detailed_description", columnDefinition = "TEXT")
    private String detailedDescription;

    @Column(name = "inception_or_birth_date", length = 64)
    private String inceptionOrBirthDate;

    @Column(name = "dissolution_or_death_date", length = 64)
    private String dissolutionOrDeathDate;

    @Column(name = "nationality_or_origin", length = 120)
    private String nationalityOrOrigin;

    @Column(name = "occupation_or_type", length = 150)
    private String occupationOrType;

    @Column(name = "associated_franchise", length = 150)
    private String associatedFranchise;

    @Column(name = "primary_image_url", length = 500)
    private String primaryImageUrl;

    @Column(name = "quality_status", nullable = false, length = 32)
    @Builder.Default
    private String qualityStatus = "DISCOVERED"; // DISCOVERED, ENRICHED, VERIFIED, NEEDS_REVIEW, REJECTED

    @Column(name = "data_quality_score", nullable = false)
    @Builder.Default
    private double dataQualityScore = 70.0;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
