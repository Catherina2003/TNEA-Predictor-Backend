package com.tnea.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "college_intelligence")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CollegeIntelligence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", unique = true, nullable = false)
    private College college;

    @Column(name = "nirf_rank")
    private Integer nirfRank;

    @Column(name = "avg_package", precision = 10, scale = 2)
    private BigDecimal avgPackage; // in LPA

    @Column(name = "highest_package", precision = 10, scale = 2)
    private BigDecimal highestPackage;

    @Column(name = "placement_pct", precision = 5, scale = 2)
    private BigDecimal placementPct;

    @Column(name = "infrastructure_summary", columnDefinition = "TEXT")
    private String infrastructureSummary;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "fetched_at")
    private LocalDateTime fetchedAt;
}