package com.studentmanagement.service;

import com.studentmanagement.model.Result;

import java.util.List;

/**
 * Abstraction defining academic result management and GPA computation operations.
 *
 * <p>Demonstrates the OOP principle of <b>Abstraction</b> via an interface contract.
 */
public interface ResultOperations {

    Result addResult(String studentId, String courseCode, String courseName, int semester, double marks);

    void updateResult(int resultId, String courseCode, String courseName, int semester, double marks);

    void deleteResult(int resultId);

    List<Result> getAllResults();

    List<Result> getResultsByStudentId(String studentId);

    double calculateGpa(String studentId);

    int getTotalResultCount();
}
