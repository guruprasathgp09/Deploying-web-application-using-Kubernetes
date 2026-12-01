package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "entity_relationships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_entity_id", nullable = false)
    private KnowledgeEntity sourceEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_entity_id")
    private KnowledgeEntity targetEntity;

    @Column(name = "target_external_id", length = 120)
    private String targetExternalId;

    @Column(name = "target_name", nullable = false, length = 200)
    private String targetName;

    @Column(name = "relation_type", nullable = false, length = 80)
    private String relationType;

    @Column(name = "source_code", nullable = false, length = 40)
    @Builder.Default
    private String sourceCode = "WIKIDATA";

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }
}
