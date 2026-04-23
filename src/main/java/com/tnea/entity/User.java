package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "verification_token", length = 200)
    private String verificationToken;

    @Column(name = "password_reset_token", length = 200)
    private String passwordResetToken;

    @Column(name = "password_reset_expiry")
    private LocalDateTime passwordResetExpiry;

    // ── Academic profile ────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    private CommunityEnum community;

    @Enumerated(EnumType.STRING)
    @Column(name = "school_board")
    private SchoolBoardEnum schoolBoard;

    @Enumerated(EnumType.STRING)
    private StreamEnum stream;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocational_group_id")
    private VocationalGroup vocationalGroup; // nullable — only for vocational stream

    @Enumerated(EnumType.STRING)
    @Column(name = "school_type")
    private SchoolTypeEnum schoolType;

    @Enumerated(EnumType.STRING)
    @Column(name = "govt_school_type")
    private GovtSchoolTypeEnum govtSchoolType; // nullable

    @Column(name = "studied_class6_to_12")
    private Boolean studiedClass6To12; // self-declared; nullable

    // ── Special categories ──────────────────────────────────────────────────

    @Column(name = "is_first_gen_graduate")
    private Boolean isFirstGenGraduate;

    @Column(name = "is_differently_abled")
    private Boolean isDifferentlyAbled;

    @Enumerated(EnumType.STRING)
    @Column(name = "da_type")
    private DaTypeEnum daType; // nullable

    @Column(name = "is_ex_servicemen_ward")
    private Boolean isExServicemenWard;

    @Column(name = "is_eminent_sports")
    private Boolean isEminentSports;

    @Column(name = "sports_achievement", columnDefinition = "TEXT")
    private String sportsAchievement; // nullable

    // ── Marks ───────────────────────────────────────────────────────────────

    @Column(precision = 5, scale = 2)
    private BigDecimal maths;

    @Column(name = "subject1", precision = 5, scale = 2)
    private BigDecimal subject1; // Physics or Vocational Subject 1

    @Column(name = "subject2", precision = 5, scale = 2)
    private BigDecimal subject2; // Chemistry or Vocational Subject 2

    // ── TNEA Rank (entered post rank-list release) ──────────────────────────

    @Column(name = "tnea_rank")
    private Integer tneaRank;

    // ── Preferences ─────────────────────────────────────────────────────────

    // Stored as comma-separated district IDs (simple approach; avoid array type for portability)
    @Column(name = "preferred_district_ids", length = 500)
    private String preferredDistrictIds; // e.g. "1,3,7"

    // ── Plan & Rate limiting ─────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PlanEnum plan = PlanEnum.FREE;

    @Column(name = "prediction_count_today")
    @Builder.Default
    private Integer predictionCountToday = 0;

    @Column(name = "last_prediction_date")
    private LocalDate lastPredictionDate;

    // ── Timestamps ───────────────────────────────────────────────────────────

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