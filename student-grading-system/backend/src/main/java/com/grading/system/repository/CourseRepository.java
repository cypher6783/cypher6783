package com.grading.system.repository;

import com.grading.system.model.Course;
import com.grading.system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    List<Course> findByLecturer(User lecturer);
    List<Course> findByLevelAndSemester(Integer level, String semester);
    List<Course> findByDepartmentAndLevel(String department, Integer level);
    List<Course> findByActive(Boolean active);
    boolean existsByCourseCode(String courseCode);
}
