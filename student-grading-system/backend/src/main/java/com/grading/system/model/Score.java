package com.grading.system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "scores", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "course_id", "session"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Score {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String session;

    @Column(nullable = false)
    private Double continuousAssessment = 0.0;

    @Column(nullable = false)
    private Double examScore = 0.0;

    @Column(nullable = false)
    private Double totalScore = 0.0;

    private String grade;

    private Double gradePoint;

    @ManyToOne
    @JoinColumn(name = "entered_by")
    private User enteredBy;

    @Column(nullable = false)
    private LocalDateTime enteredAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    public enum Status {
        DRAFT, SUBMITTED, APPROVED, PUBLISHED
    }
}
