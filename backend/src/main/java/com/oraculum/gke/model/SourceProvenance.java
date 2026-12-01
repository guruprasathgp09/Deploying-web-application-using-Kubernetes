package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "source_provenance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SourceProvenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entity_id", nullable = false)
    private KnowledgeEntity entity;

    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName;

    @Column(name = "field_value", nullable = false, length = 1000)
    private String fieldValue;

    @Column(name = "source_code", nullable = false, length = 40)
    private String sourceCode;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(nullable = false)
    @Builder.Default
    private double confidence = 0.90;

    @Column(name = "is_conflicting", nullable = false)
    @Builder.Default
    private boolean conflicting = false;

    @Column(name = "conflict_group_id", length = 64)
    private String conflictGroupId;

    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private Instant recordedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.recordedAt == null) this.recordedAt = Instant.now();
    }
}
