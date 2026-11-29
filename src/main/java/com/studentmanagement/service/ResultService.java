package com.studentmanagement.service;

import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.model.Result;
import com.studentmanagement.util.ValidationUtil;

import java.util.List;

/**
 * Business logic service for academic results, automatic grading, and GPA computation.
 * Implements {@link ResultOperations}.
 */
public class ResultService implements ResultOperations {

    private final DatabaseManager dbManager;

    public ResultService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Result addResult(String studentId, String courseCode, String courseName,
                            int semester, double marks) {
        String error = ValidationUtil.validateResultInput(
                studentId, courseCode, courseName,
                String.valueOf(semester), String.valueOf(marks)
        );
        if (error != null) {
            throw new IllegalArgumentException(error);
        }

        if (dbManager.findStudentById(studentId.trim()) == null) {
            throw new IllegalArgumentException(
                    "Student ID '" + studentId.trim() + "' does not exist. Register the student first.");
        }

        GradeCalculator.GradeEvaluation eval = GradeCalculator.evaluate(marks);
        Result result = new Result(
                0,
                studentId.trim(),
                courseCode.trim().toUpperCase(),
                courseName.trim(),
                semester,
                marks,
                eval.getLetterGrade(),
                eval.getGradePoint()
        );
        return dbManager.insertResult(result);
    }

    @Override
    public void updateResult(int resultId, String courseCode, String courseName,
                             int semester, double marks) {
        Result existing = dbManager.findResultById(resultId);
        if (existing == null) {
            throw new IllegalArgumentException("Result record #" + resultId + " was not found.");
        }

        String error = ValidationUtil.validateResultInput(
                existing.getStudentId(), courseCode, courseName,
                String.valueOf(semester), String.valueOf(marks)
        );
        if (error != null) {
            throw new IllegalArgumentException(error);
        }

        GradeCalculator.GradeEvaluation eval = GradeCalculator.evaluate(marks);
        Result updated = new Result(
                resultId,
                existing.getStudentId(),
                courseCode.trim().toUpperCase(),
                courseName.trim(),
                semester,
                marks,
                eval.getLetterGrade(),
                eval.getGradePoint()
        );
        dbManager.updateResult(updated);
    }

    @Override
    public void deleteResult(int resultId) {
        dbManager.deleteResult(resultId);
    }

    @Override
    public List<Result> getAllResults() {
        return dbManager.getAllResults();
    }

    @Override
    public List<Result> getResultsByStudentId(String studentId) {
        return dbManager.findResultsByStudentId(studentId);
    }

    public Result getResultById(int resultId) {
        return dbManager.findResultById(resultId);
    }

    @Override
    public double calculateGpa(String studentId) {
        List<Result> studentResults = getResultsByStudentId(studentId);
        if (studentResults.isEmpty()) {
            return 0.0;
        }
        double totalGradePoints = 0.0;
        for (Result r : studentResults) {
            totalGradePoints += r.getGradePoint();
        }
        return totalGradePoints / studentResults.size();
    }

    public double calculateOverallAverageMarks() {
        List<Result> all = dbManager.getAllResults();
        if (all.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Result r : all) {
            total += r.getMarks();
        }
        return total / all.size();
    }

    @Override
    public int getTotalResultCount() {
        return dbManager.getAllResults().size();
    }
}
