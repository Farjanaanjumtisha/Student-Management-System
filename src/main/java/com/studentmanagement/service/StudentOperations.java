package com.studentmanagement.service;

import com.studentmanagement.model.Student;

import java.util.List;

/**
 * Abstraction defining standard student management operations.
 *
 * <p>Demonstrates the OOP principle of <b>Abstraction</b> by separating the contract
 * of student operations from its implementation in {@link StudentService}.
 */
public interface StudentOperations {

    void registerStudent(Student student);

    void updateStudent(Student student);

    int deleteStudent(String studentId);

    Student getStudentById(String studentId);

    List<Student> getAllStudents();

    List<Student> searchStudents(String query);

    List<Student> filterStudents(String query, String department, String semesterFilter, String typeFilter);

    int getTotalStudentCount();
}
