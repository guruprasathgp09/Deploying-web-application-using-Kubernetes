package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "source_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SourceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entity_id", nullable = false)
    private KnowledgeEntity entity;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_id", nullable = false)
    private DataSourceConfig source;

    @Column(name = "external_id", nullable = false, length = 160)
    private String externalId;

    @Column(name = "source_url", nullable = false, length = 500)
    private String sourceUrl;

    @Column(name = "raw_payload_summary", columnDefinition = "TEXT")
    private String rawPayloadSummary;

    @Column(name = "license_info", nullable = false, length = 200)
    private String licenseInfo;

    @Column(name = "attribution_text", nullable = false, length = 400)
    private String attributionText;

    @Column(name = "fetched_at", nullable = false)
    @Builder.Default
    private Instant fetchedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.fetchedAt == null) this.fetchedAt = Instant.now();
    }
}
