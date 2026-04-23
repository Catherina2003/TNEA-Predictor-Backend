package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cutoff_data",
        indexes = {
                @Index(name = "idx_cutoff_college_dept", columnList = "college_id,dept_id"),
                @Index(name = "idx_cutoff_community_year", columnList = "community,year"),
                @Index(name = "idx_cutoff_stream", columnList = "stream")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CutoffData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CommunityEnum community;

    @Column(nullable = false)
    private Integer year; // e.g. 2024

    @Enumerated(EnumType.STRING)
    @Column(name = "round_type", nullable = false)
    private RoundTypeEnum roundType; // ROUND_1 through ROUND_4 / SUPPLEMENTARY

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StreamEnum stream;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocational_group_id")
    private VocationalGroup vocationalGroup; // nullable — only for vocational stream

    @Column(name = "opening_cutoff", precision = 5, scale = 2)
    private BigDecimal openingCutoff;

    @Column(name = "closing_cutoff", precision = 5, scale = 2)
    private BigDecimal closingCutoff;
}