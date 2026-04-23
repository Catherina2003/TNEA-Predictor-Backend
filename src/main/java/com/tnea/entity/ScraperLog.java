package com.tnea.entity;

import com.tnea.cmnenum.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scraper_log")
public class ScraperLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "triggered_by", nullable = false)
    private TriggeredByEnum triggeredBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScraperStatusEnum status;

    @Column(name = "rows_inserted")
    private Integer rowsInserted;

    @Column(name = "run_at", nullable = false)
    private LocalDateTime runAt;

    // getters & setters
}