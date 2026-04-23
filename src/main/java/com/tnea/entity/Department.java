package com.tnea.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "departments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "name_tamil", length = 200)
    private String nameTamil;

    @Column(unique = true, nullable = false, length = 20)
    private String code; // e.g. CSE, ECE, MECH
}