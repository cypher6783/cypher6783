package com.grading.system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "grade_scale")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeScale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String grade;

    @Column(nullable = false)
    private Double minScore;

    @Column(nullable = false)
    private Double maxScore;

    @Column(nullable = false)
    private Double gradePoint;

    @Column(nullable = false)
    private String description;
}
