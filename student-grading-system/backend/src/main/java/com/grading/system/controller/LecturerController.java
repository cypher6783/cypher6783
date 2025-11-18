package com.grading.system.controller;

import com.grading.system.dto.ApiResponse;
import com.grading.system.dto.ScoreEntryRequest;
import com.grading.system.model.Course;
import com.grading.system.model.Score;
import com.grading.system.model.User;
import com.grading.system.repository.CourseRepository;
import com.grading.system.repository.UserRepository;
import com.grading.system.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lecturer")
@CrossOrigin(origins = "*")
public class LecturerController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/courses")
    public ResponseEntity<?> getMyCourses(Authentication authentication) {
        try {
            User lecturer = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            List<Course> courses = courseRepository.findByLecturer(lecturer);
            return ResponseEntity.ok(new ApiResponse(true, "Courses retrieved successfully", courses));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/scores")
    public ResponseEntity<?> enterScore(@Valid @RequestBody ScoreEntryRequest request,
                                       Authentication authentication) {
        try {
            Score score = scoreService.enterScore(request, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Score entered successfully", score));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/scores/course/{courseId}")
    public ResponseEntity<?> getCourseScores(@PathVariable Long courseId,
                                            @RequestParam String session) {
        try {
            List<Score> scores = scoreService.getScoresByCourse(courseId, session);
            return ResponseEntity.ok(new ApiResponse(true, "Scores retrieved successfully", scores));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/scores/publish")
    public ResponseEntity<?> publishScores(@RequestBody Map<String, List<Long>> request) {
        try {
            List<Long> scoreIds = request.get("scoreIds");
            scoreService.publishScores(scoreIds);
            return ResponseEntity.ok(new ApiResponse(true, "Scores published successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
