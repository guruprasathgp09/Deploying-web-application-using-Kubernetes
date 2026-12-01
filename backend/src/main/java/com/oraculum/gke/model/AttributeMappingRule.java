package com.oraculum.gke.model;

import com.oraculum.model.Attribute;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "attribute_mappings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeMappingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_code", nullable = false, length = 40)
    private String sourceCode;

    @Column(name = "external_property", nullable = false, length = 100)
    private String externalProperty;

    @Column(name = "external_value_pattern", nullable = false, length = 160)
    private String externalValuePattern;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "attribute_id", nullable = false)
    private Attribute attribute;

    @Column(name = "mapped_tri_state", nullable = false, length = 20)
    @Builder.Default
    private String mappedTriState = "TRUE";

    @Column(name = "mapped_numeric_value", nullable = false)
    @Builder.Default
    private double mappedNumericValue = 1.0;

    @Column(name = "confidence_score", nullable = false)
    @Builder.Default
    private double confidenceScore = 0.95;

    @Column(name = "mapping_rule_type", nullable = false, length = 40)
    @Builder.Default
    private String mappingRuleType = "CONTAINS";

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }
}
