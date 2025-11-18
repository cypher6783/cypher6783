package com.grading.system.repository;

import com.grading.system.model.Result;
import com.grading.system.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    Optional<Result> findByStudentAndSessionAndSemester(Student student, String session, String semester);
    List<Result> findByStudent(Student student);
    List<Result> findByStudentAndSession(Student student, String session);
    List<Result> findBySessionAndSemesterAndLevel(String session, String semester, Integer level);
    List<Result> findByStatus(Result.Status status);
    
    @Query("SELECT r FROM Result r WHERE r.student.id = :studentId ORDER BY r.session, r.semester")
    List<Result> findByStudentIdOrderBySessionAndSemester(Long studentId);
}
