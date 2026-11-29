package com.studentmanagement.service;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Result;

import java.util.ArrayList;
import java.util.List;

// Handles academic results and GPA calculation
public class ResultService {

    private DataStore dataStore;
    private int nextId = 1;

    public ResultService(DataStore dataStore) {
        this.dataStore = dataStore;
        List<Result> list = dataStore.getResults();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getResultId() >= nextId) {
                nextId = list.get(i).getResultId() + 1;
            }
        }
    }

    public void add(String studentId, String courseCode, String courseName, int semester, double marks) {
        String grade = GradeCalculator.getGrade(marks);
        double gradePoint = GradeCalculator.getGradePoint(marks);

        Result result = new Result(nextId++, studentId, courseCode, courseName, semester, marks, grade, gradePoint);
        dataStore.getResults().add(result);
        dataStore.saveResults();
    }

    public void update(int resultId, String courseCode, String courseName, int semester, double marks) {
        List<Result> list = dataStore.getResults();
        for (int i = 0; i < list.size(); i++) {
            Result r = list.get(i);
            if (r.getResultId() == resultId) {
                r.setCourseCode(courseCode);
                r.setCourseName(courseName);
                r.setSemester(semester);
                r.setMarks(marks);
                r.setGrade(GradeCalculator.getGrade(marks));
                r.setGradePoint(GradeCalculator.getGradePoint(marks));
                dataStore.saveResults();
                return;
            }
        }
        throw new IllegalArgumentException("Result not found: ID " + resultId);
    }

    public void delete(int resultId) {
        List<Result> list = dataStore.getResults();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getResultId() == resultId) {
                list.remove(i);
                dataStore.saveResults();
                return;
            }
        }
        throw new IllegalArgumentException("Result not found: ID " + resultId);
    }

    public List<Result> getAll() {
        return dataStore.getResults();
    }

    public List<Result> getByStudentId(String studentId) {
        List<Result> matches = new ArrayList<>();
        List<Result> list = dataStore.getResults();
        for (int i = 0; i < list.size(); i++) {
            Result r = list.get(i);
            if (r.getStudentId().equalsIgnoreCase(studentId)) {
                matches.add(r);
            }
        }
        return matches;
    }

    public Result findById(int resultId) {
        List<Result> list = dataStore.getResults();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getResultId() == resultId) {
                return list.get(i);
            }
        }
        return null;
    }

    public double calculateGpa(String studentId) {
        List<Result> list = getByStudentId(studentId);
        if (list.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (int i = 0; i < list.size(); i++) {
            total += list.get(i).getGradePoint();
        }
        return total / list.size();
    }

    public double getOverallAvgMarks() {
        List<Result> list = dataStore.getResults();
        if (list.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (int i = 0; i < list.size(); i++) {
            total += list.get(i).getMarks();
        }
        return total / list.size();
    }

    public int getTotalCount() {
        return dataStore.getResults().size();
    }
}
