package com.grading.system.repository;

import com.grading.system.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByMatricNumber(String matricNumber);
    Optional<Student> findByUserId(Long userId);
    List<Student> findByDepartmentAndLevel(String department, Integer level);
    List<Student> findByLevel(Integer level);
    List<Student> findByActive(Boolean active);
    boolean existsByMatricNumber(String matricNumber);
    boolean existsByEmail(String email);
}
