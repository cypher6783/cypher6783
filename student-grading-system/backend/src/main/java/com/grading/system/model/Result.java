package com.grading.system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "results", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "session", "semester"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String session;

    @Column(nullable = false)
    private String semester;

    @Column(nullable = false)
    private Integer level;

    @Column(nullable = false)
    private Double gpa = 0.0;

    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(nullable = false)
    private Integer totalCreditUnits = 0;

    @Column(nullable = false)
    private Integer cumulativeCreditUnits = 0;

    @Column(nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    public enum Status {
        DRAFT, PUBLISHED, LOCKED
    }
}
