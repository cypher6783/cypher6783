package com.grading.system.service;

import com.grading.system.model.GradeScale;
import com.grading.system.repository.GradeScaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GradeService {

    @Autowired
    private GradeScaleRepository gradeScaleRepository;

    public GradeScale getGradeByScore(Double score) {
        return gradeScaleRepository.findByScoreRange(score)
                .orElseThrow(() -> new RuntimeException("No grade found for score: " + score));
    }

    public List<GradeScale> getAllGrades() {
        return gradeScaleRepository.findAll();
    }

    public void initializeDefaultGradeScale() {
        if (gradeScaleRepository.count() == 0) {
            gradeScaleRepository.save(new GradeScale(null, "A", 70.0, 100.0, 4.0, "Excellent"));
            gradeScaleRepository.save(new GradeScale(null, "B", 60.0, 69.9, 3.0, "Very Good"));
            gradeScaleRepository.save(new GradeScale(null, "C", 50.0, 59.9, 2.0, "Good"));
            gradeScaleRepository.save(new GradeScale(null, "D", 45.0, 49.9, 1.0, "Fair"));
            gradeScaleRepository.save(new GradeScale(null, "F", 0.0, 44.9, 0.0, "Fail"));
        }
    }
}
