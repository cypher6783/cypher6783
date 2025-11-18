package com.grading.system.service;

import com.grading.system.model.*;
import com.grading.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private ScoreRepository scoreRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Transactional
    public Result generateResult(Long studentId, String session, String semester) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Score> scores = scoreRepository.findByStudentAndSession(student, session).stream()
                .filter(s -> s.getCourse().getSemester().equals(semester))
                .filter(s -> s.getStatus() == Score.Status.PUBLISHED)
                .collect(Collectors.toList());

        if (scores.isEmpty()) {
            throw new RuntimeException("No published scores found for this student in the specified session and semester");
        }

        double totalGradePoints = 0.0;
        int totalCreditUnits = 0;

        for (Score score : scores) {
            double gradePoint = score.getGradePoint() * score.getCourse().getCreditUnit();
            totalGradePoints += gradePoint;
            totalCreditUnits += score.getCourse().getCreditUnit();
        }

        double gpa = totalCreditUnits > 0 ? totalGradePoints / totalCreditUnits : 0.0;

        List<Result> previousResults = resultRepository.findByStudent(student);
        double cumulativeGradePoints = totalGradePoints;
        int cumulativeCreditUnits = totalCreditUnits;

        for (Result prevResult : previousResults) {
            if (!prevResult.getSession().equals(session) || !prevResult.getSemester().equals(semester)) {
                List<Score> prevScores = scoreRepository.findByStudentAndSession(student, prevResult.getSession()).stream()
                        .filter(s -> s.getCourse().getSemester().equals(prevResult.getSemester()))
                        .filter(s -> s.getStatus() == Score.Status.PUBLISHED)
                        .collect(Collectors.toList());

                for (Score score : prevScores) {
                    cumulativeGradePoints += score.getGradePoint() * score.getCourse().getCreditUnit();
                    cumulativeCreditUnits += score.getCourse().getCreditUnit();
                }
            }
        }

        double cgpa = cumulativeCreditUnits > 0 ? cumulativeGradePoints / cumulativeCreditUnits : 0.0;

        Result result = resultRepository.findByStudentAndSessionAndSemester(student, session, semester)
                .orElse(new Result());

        result.setStudent(student);
        result.setSession(session);
        result.setSemester(semester);
        result.setLevel(student.getLevel());
        result.setGpa(Math.round(gpa * 100.0) / 100.0);
        result.setCgpa(Math.round(cgpa * 100.0) / 100.0);
        result.setTotalCreditUnits(totalCreditUnits);
        result.setCumulativeCreditUnits(cumulativeCreditUnits);
        result.setStatus(Result.Status.PUBLISHED);

        return resultRepository.save(result);
    }

    public List<Result> getStudentResults(Long studentId) {
        return resultRepository.findByStudentIdOrderBySessionAndSemester(studentId);
    }

    public Result getStudentResult(Long studentId, String session, String semester) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return resultRepository.findByStudentAndSessionAndSemester(student, session, semester)
                .orElseThrow(() -> new RuntimeException("Result not found"));
    }
}
