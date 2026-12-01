package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "entity_duplicates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityDuplicate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "entity_a_id", nullable = false)
    private KnowledgeEntity entityA;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "entity_b_id", nullable = false)
    private KnowledgeEntity entityB;

    @Column(name = "similarity_score", nullable = false)
    private double similarityScore;

    @Column(name = "match_reason", nullable = false, length = 300)
    private String matchReason;

    @Column(nullable = false, length = 24)
    @Builder.Default
    private String status = "PENDING"; // PENDING, MERGED, NOT_DUPLICATE

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }
}
