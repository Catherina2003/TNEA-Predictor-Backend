package com.tnea.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vocational_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VocationalGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(unique = true, nullable = false, length = 20)
    private String code;

    // Subject 1 info (e.g. "CS Theory", weight used for display only — formula is always /2)
    @Column(name = "subject1_name", nullable = false, length = 100)
    private String subject1Name;

    @Column(name = "subject1_weight")
    private Double subject1Weight; // always 0.5 per formula, stored for reference

    // Subject 2 info
    @Column(name = "subject2_name", nullable = false, length = 100)
    private String subject2Name;

    @Column(name = "subject2_weight")
    private Double subject2Weight;
}