package com.grading.system.repository;

import com.grading.system.model.Course;
import com.grading.system.model.Score;
import com.grading.system.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {
    Optional<Score> findByStudentAndCourseAndSession(Student student, Course course, String session);
    List<Score> findByStudent(Student student);
    List<Score> findByStudentAndSession(Student student, String session);
    List<Score> findByCourseAndSession(Course course, String session);
    List<Score> findByStatus(Score.Status status);
    
    @Query("SELECT s FROM Score s WHERE s.student.id = :studentId AND s.status = 'PUBLISHED'")
    List<Score> findPublishedScoresByStudentId(Long studentId);
    
    @Query("SELECT s FROM Score s WHERE s.course.id = :courseId AND s.session = :session")
    List<Score> findByCourseIdAndSession(Long courseId, String session);
}
