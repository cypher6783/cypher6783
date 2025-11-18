package com.grading.system.repository;

import com.grading.system.model.GradeScale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GradeScaleRepository extends JpaRepository<GradeScale, Long> {
    Optional<GradeScale> findByGrade(String grade);
    
    @Query("SELECT g FROM GradeScale g WHERE :score >= g.minScore AND :score <= g.maxScore")
    Optional<GradeScale> findByScoreRange(Double score);
}
