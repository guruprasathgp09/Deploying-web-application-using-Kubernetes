package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "ingestion_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngestionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_type", nullable = false, length = 48)
    private String jobType;

    @Column(name = "source_code", nullable = false, length = 40)
    private String sourceCode;

    @Column(name = "target_category_slug", length = 80)
    private String targetCategorySlug;

    @Column(name = "query_text", length = 250)
    private String queryText;

    @Column(nullable = false, length = 32)
    @Builder.Default
    private String status = "RUNNING"; // RUNNING, PAUSED, COMPLETED, FAILED, CANCELLED

    @Column(name = "total_records", nullable = false)
    @Builder.Default
    private int totalRecords = 0;

    @Column(name = "processed_records", nullable = false)
    @Builder.Default
    private int processedRecords = 0;

    @Column(name = "imported_records", nullable = false)
    @Builder.Default
    private int importedRecords = 0;

    @Column(name = "skipped_records", nullable = false)
    @Builder.Default
    private int skippedRecords = 0;

    @Column(name = "failed_records", nullable = false)
    @Builder.Default
    private int failedRecords = 0;

    @Column(name = "cursor_token", length = 200)
    private String cursorToken;

    @Column(name = "error_summary", length = 1000)
    private String errorSummary;

    @Column(name = "started_at", nullable = false)
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.startedAt == null) this.startedAt = now;
        if (this.createdAt == null) this.createdAt = now;
    }
}
