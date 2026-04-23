package com.tnea.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "college_dept_intelligence",
        uniqueConstraints = @UniqueConstraint(columnNames = {"college_id", "dept_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CollegeDeptIntelligence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;

    @Column(name = "dept_reputation", columnDefinition = "TEXT")
    private String deptReputation;

    @Column(name = "placement_summary", columnDefinition = "TEXT")
    private String placementSummary;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @Column(name = "fetched_at")
    private LocalDateTime fetchedAt;
}