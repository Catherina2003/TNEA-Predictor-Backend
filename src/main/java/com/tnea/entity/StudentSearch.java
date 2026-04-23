package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_searches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // nullable for anonymous searches

    @Column(name = "cutoff_score", precision = 5, scale = 2)
    private BigDecimal cutoffScore;

    @Enumerated(EnumType.STRING)
    private CommunityEnum community;

    @Enumerated(EnumType.STRING)
    private StreamEnum stream;

    // Comma-separated dept IDs selected during search
    @Column(name = "selected_dept_ids", length = 500)
    private String selectedDeptIds;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "searched_at", updatable = false)
    private LocalDateTime searchedAt;

    @PrePersist
    protected void onCreate() {
        searchedAt = LocalDateTime.now();
    }
}