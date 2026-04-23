package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "colleges")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class College {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tnea_code", unique = true, nullable = false, length = 10)
    private String tneaCode;

    @Column(nullable = false, length = 300)
    private String name;

    @Column(name = "name_tamil", length = 300)
    private String nameTamil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CollegeTypeEnum type; // GOVT / AIDED / PRIVATE

    @Enumerated(EnumType.STRING)
    @Column(name = "affiliation_type", nullable = false)
    private AffiliationTypeEnum affiliationType; // AFFILIATED / AUTONOMOUS

    @Enumerated(EnumType.STRING)
    private TierEnum tier; // TIER1 / TIER2 / TIER3 — computed by tier engine

    @Column(name = "tier_score")
    private BigDecimal tierScore;

    @Column(name = "tier_updated_at")
    private LocalDateTime tierUpdatedAt;

    @Column(name = "nirf_rank")
    private Integer nirfRank;

    @Column(name = "nirf_year")
    private Integer nirfYear;

    @Column(length = 500)
    private String website;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}