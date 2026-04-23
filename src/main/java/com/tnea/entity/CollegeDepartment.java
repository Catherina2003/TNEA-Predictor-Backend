package com.tnea.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "college_departments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"college_id", "dept_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CollegeDepartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id", nullable = false)
    private Department department;

    // Intake capacity (optional, can be seeded later)
    @Column
    private Integer intake;
}