package com.grading.system.service;

import com.grading.system.model.*;
import com.grading.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setFirstLogin(true);
        user.setActive(true);
        return userRepository.save(user);
    }

    @Transactional
    public Student createStudent(Student student, String password) {
        if (studentRepository.existsByMatricNumber(student.getMatricNumber())) {
            throw new RuntimeException("Matric number already exists");
        }
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(student.getMatricNumber());
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(student.getFullName());
        user.setEmail(student.getEmail());
        user.setRole(User.Role.STUDENT);
        user.setFirstLogin(true);
        user.setActive(true);
        user = userRepository.save(user);

        student.setUser(user);
        student.setActive(true);
        return studentRepository.save(student);
    }

    @Transactional
    public Course createCourse(Course course) {
        if (courseRepository.existsByCourseCode(course.getCourseCode())) {
            throw new RuntimeException("Course code already exists");
        }
        course.setActive(true);
        return courseRepository.save(course);
    }

    public List<User> getAllLecturers() {
        return userRepository.findByRoleAndActive(User.Role.LECTURER, true);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findByActive(true);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findByActive(true);
    }

    @Transactional
    public Course assignLecturerToCourse(Long courseId, Long lecturerId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        User lecturer = userRepository.findById(lecturerId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        if (lecturer.getRole() != User.Role.LECTURER) {
            throw new RuntimeException("User is not a lecturer");
        }

        course.setLecturer(lecturer);
        return courseRepository.save(course);
    }
}
