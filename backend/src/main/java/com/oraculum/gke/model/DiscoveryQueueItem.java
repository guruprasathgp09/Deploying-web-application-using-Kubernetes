package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "discovery_queue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoveryQueueItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_code", nullable = false, length = 40)
    private String sourceCode;

    @Column(name = "external_id", length = 160)
    private String externalId;

    @Column(name = "entity_name_hint", nullable = false, length = 200)
    private String entityNameHint;

    @Column(name = "category_slug_hint", length = 80)
    private String categorySlugHint;

    @Column(name = "discovered_from_entity_id")
    private Long discoveredFromEntityId;

    @Column(nullable = false)
    @Builder.Default
    private int priority = 5;

    @Column(nullable = false, length = 24)
    @Builder.Default
    private String status = "PENDING"; // PENDING, PROCESSING, COMPLETED, FAILED, SKIPPED

    @Column(nullable = false)
    @Builder.Default
    private int attempts = 0;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }
}
