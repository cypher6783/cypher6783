package com.grading.system.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ScoreEntryRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Session is required")
    private String session;

    @NotNull(message = "CA score is required")
    @Min(value = 0, message = "CA score must be at least 0")
    @Max(value = 30, message = "CA score must not exceed 30")
    private Double continuousAssessment;

    @NotNull(message = "Exam score is required")
    @Min(value = 0, message = "Exam score must be at least 0")
    @Max(value = 70, message = "Exam score must not exceed 70")
    private Double examScore;
}
