package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "data_sources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataSourceConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "source_type", nullable = false, length = 40)
    private String sourceType;

    @Column(name = "base_url", nullable = false, length = 300)
    private String baseUrl;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "rate_limit_rpm", nullable = false)
    @Builder.Default
    private int rateLimitRpm = 30;

    @Column(name = "daily_quota", nullable = false)
    @Builder.Default
    private int dailyQuota = 10000;

    @Column(name = "requests_today", nullable = false)
    @Builder.Default
    private long requestsToday = 0;

    @Column(name = "total_requests", nullable = false)
    @Builder.Default
    private long totalRequests = 0;

    @Column(name = "failed_requests", nullable = false)
    @Builder.Default
    private long failedRequests = 0;

    @Column(name = "requires_api_key", nullable = false)
    @Builder.Default
    private boolean requiresApiKey = false;

    @Column(name = "api_key_configured", nullable = false)
    @Builder.Default
    private boolean apiKeyConfigured = true;

    @Column(name = "license_policy", nullable = false, length = 200)
    private String licensePolicy;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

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
