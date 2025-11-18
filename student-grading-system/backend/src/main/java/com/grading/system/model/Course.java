package com.grading.system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String courseCode;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Integer creditUnit;

    @Column(nullable = false)
    private String semester;

    @Column(nullable = false)
    private Integer level;

    private String department;

    @ManyToOne
    @JoinColumn(name = "lecturer_id")
    private User lecturer;

    @Column(nullable = false)
    private Boolean active = true;
}
