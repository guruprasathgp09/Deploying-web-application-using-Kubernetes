package com.oraculum.gke.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "image_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entity_id", nullable = false)
    private KnowledgeEntity entity;

    @Column(name = "original_url", nullable = false, length = 500)
    private String originalUrl;

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Column(name = "source_code", nullable = false, length = 40)
    private String sourceCode;

    @Column(name = "creator_name", length = 200)
    private String creatorName;

    @Column(name = "license_type", nullable = false, length = 120)
    private String licenseType;

    @Column(name = "attribution_text", nullable = false, length = 400)
    private String attributionText;

    @Column
    private Integer width;

    @Column
    private Integer height;

    @Column(name = "usage_permission_status", nullable = false, length = 32)
    @Builder.Default
    private String usagePermissionStatus = "PERMITTED"; // PERMITTED, RESTRICTED, BROKEN, FALLBACK

    @Column(name = "image_hash", length = 120)
    private String imageHash;

    @Column(name = "is_broken", nullable = false)
    @Builder.Default
    private boolean broken = false;

    @Column(name = "retrieved_at", nullable = false)
    @Builder.Default
    private Instant retrievedAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.retrievedAt == null) this.retrievedAt = Instant.now();
    }
}
