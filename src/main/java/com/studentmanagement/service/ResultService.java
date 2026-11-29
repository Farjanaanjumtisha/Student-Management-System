package com.studentmanagement.service;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Result;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all academic result operations and GPA calculation.
 * Works directly with the DataStore's result list.
 */
public class ResultService {

    private final DataStore dataStore;
    private int nextId = 1; // auto-incremented result ID

    public ResultService(DataStore dataStore) {
        this.dataStore = dataStore;
        // Find the highest existing result ID so we don't reuse IDs
        for (Result r : dataStore.getResults()) {
            if (r.getResultId() >= nextId) {
                nextId = r.getResultId() + 1;
            }
        }
    }

    // ── Add a new result (grade is calculated automatically) ──────────────────
    public void add(String studentId, String courseCode, String courseName,
                    int semester, double marks) {
        String grade      = GradeCalculator.getGrade(marks);
        double gradePoint = GradeCalculator.getGradePoint(marks);

        Result result = new Result(nextId++, studentId, courseCode, courseName,
                semester, marks, grade, gradePoint);
        dataStore.getResults().add(result);
        dataStore.saveResults();
    }

    // ── Update marks and recalculate grade automatically ──────────────────────
    public void update(int resultId, String courseCode, String courseName,
                       int semester, double marks) {
        for (Result r : dataStore.getResults()) {
            if (r.getResultId() == resultId) {
                r.setCourseCode(courseCode);
                r.setCourseName(courseName);
                r.setSemester(semester);
                r.setMarks(marks);
                r.setGrade(GradeCalculator.getGrade(marks));       // auto recalculate
                r.setGradePoint(GradeCalculator.getGradePoint(marks));
                dataStore.saveResults();
                return;
            }
        }
        throw new IllegalArgumentException("Result not found: ID " + resultId);
    }

    // ── Delete a result by its ID ─────────────────────────────────────────────
    public void delete(int resultId) {
        boolean removed = dataStore.getResults()
                .removeIf(r -> r.getResultId() == resultId);
        if (!removed) {
            throw new IllegalArgumentException("Result not found: ID " + resultId);
        }
        dataStore.saveResults();
    }

    // ── Get all results ───────────────────────────────────────────────────────
    public List<Result> getAll() {
        return dataStore.getResults();
    }

    // ── Get results for one student ───────────────────────────────────────────
    public List<Result> getByStudentId(String studentId) {
        List<Result> list = new ArrayList<>();
        for (Result r : dataStore.getResults()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)) {
                list.add(r);
            }
        }
        return list;
    }

    // ── Find one result by ID ─────────────────────────────────────────────────
    public Result findById(int resultId) {
        for (Result r : dataStore.getResults()) {
            if (r.getResultId() == resultId) {
                return r;
            }
        }
        return null;
    }

    // ── Calculate GPA (average grade point) for a student ────────────────────
    public double calculateGpa(String studentId) {
        List<Result> results = getByStudentId(studentId);
        if (results.isEmpty()) return 0.0;
        double total = 0;
        for (Result r : results) {
            total += r.getGradePoint();
        }
        return total / results.size();
    }

    // ── Calculate overall average marks across all stored results ─────────────
    public double getOverallAvgMarks() {
        List<Result> all = dataStore.getResults();
        if (all.isEmpty()) return 0.0;
        double total = 0;
        for (Result r : all) total += r.getMarks();
        return total / all.size();
    }

    public int getTotalCount() {
        return dataStore.getResults().size();
    }
}
