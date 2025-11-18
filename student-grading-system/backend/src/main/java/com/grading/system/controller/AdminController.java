package com.grading.system.controller;

import com.grading.system.dto.ApiResponse;
import com.grading.system.model.*;
import com.grading.system.service.AdminService;
import com.grading.system.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ResultService resultService;

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            User createdUser = adminService.createUser(user);
            return ResponseEntity.ok(new ApiResponse(true, "User created successfully", createdUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/students")
    public ResponseEntity<?> createStudent(@RequestBody Map<String, Object> request) {
        try {
            Student student = new Student();
            student.setMatricNumber((String) request.get("matricNumber"));
            student.setFullName((String) request.get("fullName"));
            student.setDepartment((String) request.get("department"));
            student.setLevel((Integer) request.get("level"));
            student.setEmail((String) request.get("email"));

            String password = (String) request.getOrDefault("password", "student123");

            Student createdStudent = adminService.createStudent(student, password);
            return ResponseEntity.ok(new ApiResponse(true, "Student created successfully", createdStudent));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/courses")
    public ResponseEntity<?> createCourse(@RequestBody Course course) {
        try {
            Course createdCourse = adminService.createCourse(course);
            return ResponseEntity.ok(new ApiResponse(true, "Course created successfully", createdCourse));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/lecturers")
    public ResponseEntity<?> getAllLecturers() {
        List<User> lecturers = adminService.getAllLecturers();
        return ResponseEntity.ok(new ApiResponse(true, "Lecturers retrieved successfully", lecturers));
    }

    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents() {
        List<Student> students = adminService.getAllStudents();
        return ResponseEntity.ok(new ApiResponse(true, "Students retrieved successfully", students));
    }

    @GetMapping("/courses")
    public ResponseEntity<?> getAllCourses() {
        List<Course> courses = adminService.getAllCourses();
        return ResponseEntity.ok(new ApiResponse(true, "Courses retrieved successfully", courses));
    }

    @PutMapping("/courses/{courseId}/assign-lecturer/{lecturerId}")
    public ResponseEntity<?> assignLecturer(@PathVariable Long courseId, @PathVariable Long lecturerId) {
        try {
            Course course = adminService.assignLecturerToCourse(courseId, lecturerId);
            return ResponseEntity.ok(new ApiResponse(true, "Lecturer assigned successfully", course));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/results/generate")
    public ResponseEntity<?> generateResult(@RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            String session = (String) request.get("session");
            String semester = (String) request.get("semester");

            Result result = resultService.generateResult(studentId, session, semester);
            return ResponseEntity.ok(new ApiResponse(true, "Result generated successfully", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
