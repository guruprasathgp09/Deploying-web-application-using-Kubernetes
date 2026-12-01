package com.oraculum.gke.model;

import com.oraculum.model.Attribute;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "entity_attributes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_entity_attr", columnNames = {"entity_id", "attribute_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entity_id", nullable = false)
    private KnowledgeEntity entity;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "attribute_id", nullable = false)
    private Attribute attribute;

    @Column(name = "tri_state_value", nullable = false, length = 20)
    @Builder.Default
    private String triStateValue = "UNKNOWN"; // TRUE, FALSE, PARTIAL, UNKNOWN

    @Column(name = "numeric_value")
    private Double numericValue; // null when UNKNOWN!

    @Column(name = "confidence_score", nullable = false)
    @Builder.Default
    private double confidenceScore = 0.85;

    @Column(name = "evidence_text", length = 400)
    private String evidenceText;

    @Column(name = "source_code", nullable = false, length = 40)
    @Builder.Default
    private String sourceCode = "WIKIDATA";

    @Column(name = "extraction_method", nullable = false, length = 40)
    @Builder.Default
    private String extractionMethod = "DETERMINISTIC_PROPERTY";

    @Column(name = "verification_status", nullable = false, length = 24)
    @Builder.Default
    private String verificationStatus = "VERIFIED";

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
