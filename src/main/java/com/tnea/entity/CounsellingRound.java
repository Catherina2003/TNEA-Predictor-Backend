package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "counselling_rounds",
        uniqueConstraints = @UniqueConstraint(columnNames = {"academic_year", "round_type"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CounsellingRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "round_type", nullable = false)
    private RoundTypeEnum roundType;

    @Column(name = "rank_from")
    private Integer rankFrom;

    @Column(name = "rank_to")
    private Integer rankTo;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}