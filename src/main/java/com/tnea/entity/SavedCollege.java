package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "saved_colleges",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "college_id", "dept_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SavedCollege {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "chance_label")
    private ChanceLabelEnum chanceLabel;

    @Column(name = "chance_pct", precision = 5, scale = 2)
    private BigDecimal chancePct;

    @Column(name = "ai_reason", columnDefinition = "TEXT")
    private String aiReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "round_eligible")
    private RoundTypeEnum roundEligible;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}