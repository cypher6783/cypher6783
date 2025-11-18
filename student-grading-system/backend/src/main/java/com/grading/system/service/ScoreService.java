package com.grading.system.service;

import com.grading.system.dto.ScoreEntryRequest;
import com.grading.system.model.*;
import com.grading.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScoreService {

    @Autowired
    private ScoreRepository scoreRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GradeService gradeService;

    @Transactional
    public Score enterScore(ScoreEntryRequest request, String username) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        User lecturer = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        Score score = scoreRepository.findByStudentAndCourseAndSession(student, course, request.getSession())
                .orElse(new Score());

        score.setStudent(student);
        score.setCourse(course);
        score.setSession(request.getSession());
        score.setContinuousAssessment(request.getContinuousAssessment());
        score.setExamScore(request.getExamScore());
        
        Double totalScore = request.getContinuousAssessment() + request.getExamScore();
        score.setTotalScore(totalScore);

        GradeScale gradeScale = gradeService.getGradeByScore(totalScore);
        score.setGrade(gradeScale.getGrade());
        score.setGradePoint(gradeScale.getGradePoint());

        score.setEnteredBy(lecturer);
        score.setUpdatedAt(LocalDateTime.now());

        return scoreRepository.save(score);
    }

    public List<Score> getScoresByCourse(Long courseId, String session) {
        return scoreRepository.findByCourseIdAndSession(courseId, session);
    }

    public List<Score> getScoresByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return scoreRepository.findPublishedScoresByStudentId(studentId);
    }

    @Transactional
    public void publishScores(List<Long> scoreIds) {
        for (Long scoreId : scoreIds) {
            Score score = scoreRepository.findById(scoreId)
                    .orElseThrow(() -> new RuntimeException("Score not found: " + scoreId));
            score.setStatus(Score.Status.PUBLISHED);
            scoreRepository.save(score);
        }
    }
}
