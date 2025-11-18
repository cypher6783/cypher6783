package com.grading.system.controller;

import com.grading.system.dto.ApiResponse;
import com.grading.system.model.Result;
import com.grading.system.model.Score;
import com.grading.system.model.Student;
import com.grading.system.repository.StudentRepository;
import com.grading.system.repository.UserRepository;
import com.grading.system.service.ResultService;
import com.grading.system.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        try {
            var user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Student profile not found"));
            return ResponseEntity.ok(new ApiResponse(true, "Profile retrieved successfully", student));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/scores")
    public ResponseEntity<?> getMyScores(Authentication authentication) {
        try {
            var user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            List<Score> scores = scoreService.getScoresByStudent(student.getId());
            return ResponseEntity.ok(new ApiResponse(true, "Scores retrieved successfully", scores));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/results")
    public ResponseEntity<?> getMyResults(Authentication authentication) {
        try {
            var user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            List<Result> results = resultService.getStudentResults(student.getId());
            return ResponseEntity.ok(new ApiResponse(true, "Results retrieved successfully", results));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/results/{session}/{semester}")
    public ResponseEntity<?> getResult(@PathVariable String session,
                                      @PathVariable String semester,
                                      Authentication authentication) {
        try {
            var user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));
            Result result = resultService.getStudentResult(student.getId(), session, semester);
            return ResponseEntity.ok(new ApiResponse(true, "Result retrieved successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
