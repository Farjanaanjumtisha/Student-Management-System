package com.studentmanagement.service;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;

import java.util.ArrayList;
import java.util.List;

// Handles adding, updating, deleting, and searching students
public class StudentService {

    private DataStore dataStore;

    public StudentService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public void add(Student student) {
        if (findById(student.getStudentId()) != null) {
            throw new IllegalArgumentException("Student ID already exists: " + student.getStudentId());
        }
        dataStore.getStudents().add(student);
        dataStore.saveStudents();
    }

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

    public void delete(String studentId) {
        List<Student> students = dataStore.getStudents();
        boolean removed = false;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(studentId)) {
                students.remove(i);
                removed = true;
                break;
            }
        }
        if (!removed) {
            throw new IllegalArgumentException("Student not found: " + studentId);
        }

        // Remove all results belonging to this student
        List<Result> results = dataStore.getResults();
        for (int i = results.size() - 1; i >= 0; i--) {
            if (results.get(i).getStudentId().equalsIgnoreCase(studentId)) {
                results.remove(i);
            }
        }

        // Remove their login account
        List<String[]> users = dataStore.getUsers();
        for (int i = users.size() - 1; i >= 0; i--) {
            if (users.get(i)[0].equalsIgnoreCase(studentId)) {
                users.remove(i);
            }
        }

        dataStore.saveStudents();
        dataStore.saveResults();
        dataStore.saveUsers();
    }

    public Student findById(String studentId) {
        List<Student> list = dataStore.getStudents();
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            if (s.getStudentId().equalsIgnoreCase(studentId)) {
                return s;
            }
        }
        return null;
    }

    public List<Student> getAll() {
        return dataStore.getStudents();
    }

    public List<Student> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAll();
        }
        String keyword = query.trim().toLowerCase();
        List<Student> matches = new ArrayList<>();
        List<Student> list = dataStore.getStudents();
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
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
