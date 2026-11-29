package com.studentmanagement.service;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all student CRUD operations (add, update, delete, search).
 * Works directly with the DataStore's student list.
 */
public class StudentService {

    private final DataStore dataStore;

    public StudentService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    // ── Add a new student ─────────────────────────────────────────────────────
    public void add(Student student) {
        if (findById(student.getStudentId()) != null) {
            throw new IllegalArgumentException("Student ID '" + student.getStudentId() + "' already exists.");
        }
        dataStore.getStudents().add(student);
        dataStore.saveStudents();
    }

    // ── Update an existing student's details ──────────────────────────────────
    public void update(Student updated) {
        List<Student> list = dataStore.getStudents();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStudentId().equalsIgnoreCase(updated.getStudentId())) {
                list.set(i, updated);
                dataStore.saveStudents();
                return;
            }
        }
        throw new IllegalArgumentException("Student ID not found: " + updated.getStudentId());
    }

    // ── Delete a student and all their results ────────────────────────────────
    public void delete(String studentId) {
        boolean removed = dataStore.getStudents()
                .removeIf(s -> s.getStudentId().equalsIgnoreCase(studentId));
        if (!removed) {
            throw new IllegalArgumentException("Student not found: " + studentId);
        }

        // Also delete this student's results (cascade delete)
        dataStore.getResults()
                .removeIf(r -> r.getStudentId().equalsIgnoreCase(studentId));

        // Also remove their login account
        dataStore.getUsers()
                .removeIf(u -> u[0].equalsIgnoreCase(studentId));

        dataStore.saveStudents();
        dataStore.saveResults();
        dataStore.saveUsers();
    }

    // ── Find one student by ID ────────────────────────────────────────────────
    public Student findById(String studentId) {
        for (Student s : dataStore.getStudents()) {
            if (s.getStudentId().equalsIgnoreCase(studentId)) {
                return s;
            }
        }
        return null;
    }

    // ── Get all registered students ───────────────────────────────────────────
    public List<Student> getAll() {
        return dataStore.getStudents();
    }

    // ── Search by ID, name, or department ────────────────────────────────────
    public List<Student> search(String query) {
        if (query == null || query.isBlank()) {
            return getAll();
        }
        String keyword = query.toLowerCase();
        List<Student> matches = new ArrayList<>();
        for (Student s : dataStore.getStudents()) {
            if (s.getStudentId().toLowerCase().contains(keyword)
                    || s.getFullName().toLowerCase().contains(keyword)
                    || s.getDepartment().toLowerCase().contains(keyword)) {
                matches.add(s);
            }
        }
        return matches;
    }

    public int getTotalCount() {
        return dataStore.getStudents().size();
    }
}
