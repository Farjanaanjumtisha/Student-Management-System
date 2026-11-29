package com.studentmanagement.service;

import com.studentmanagement.database.DatabaseInitializer;
import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.model.UserAccount.Role;
import com.studentmanagement.util.ValidationUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Business logic service for managing student records.
 * Implements {@link StudentOperations}.
 */
public class StudentService implements StudentOperations {

    private final DatabaseManager dbManager;

    public StudentService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student data cannot be null.");
        }
        String error = ValidationUtil.validateStudentInput(
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getPhone(),
                student.getDepartment(),
                String.valueOf(student.getSemester())
        );
        if (error != null) {
            throw new IllegalArgumentException(error);
        }

        dbManager.insertStudent(student);
        // Automatically provision a student login account so the newly registered student can sign in.
        dbManager.insertUserIfAbsent(new UserAccount(
                student.getStudentId(),
                DatabaseInitializer.DEFAULT_STUDENT_PASSWORD,
                Role.STUDENT,
                student.getStudentId()
        ));
    }

    @Override
    public void updateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student data cannot be null.");
        }
        String error = ValidationUtil.validateStudentInput(
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getPhone(),
                student.getDepartment(),
                String.valueOf(student.getSemester())
        );
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        dbManager.updateStudent(student);
    }

    @Override
    public int deleteStudent(String studentId) {
        if (!ValidationUtil.isNotBlank(studentId)) {
            throw new IllegalArgumentException("Student ID is required for deletion.");
        }
        return dbManager.deleteStudentCascade(studentId.trim());
    }

    @Override
    public Student getStudentById(String studentId) {
        return dbManager.findStudentById(studentId);
    }

    @Override
    public List<Student> getAllStudents() {
        return dbManager.getAllStudents();
    }

    @Override
    public List<Student> searchStudents(String query) {
        List<Student> all = dbManager.getAllStudents();
        if (!ValidationUtil.isNotBlank(query)) {
            return all;
        }
        String needle = query.trim().toLowerCase();
        List<Student> matched = new ArrayList<>();
        for (Student s : all) {
            if (s.getStudentId().toLowerCase().contains(needle)
                    || s.getFullName().toLowerCase().contains(needle)
                    || s.getDepartment().toLowerCase().contains(needle)) {
                matched.add(s);
            }
        }
        return matched;
    }

    @Override
    public List<Student> filterStudents(String query, String department,
                                        String semesterFilter, String typeFilter) {
        List<Student> base = searchStudents(query);
        List<Student> filtered = new ArrayList<>();

        for (Student s : base) {
            if (ValidationUtil.isNotBlank(department) && !"All Departments".equalsIgnoreCase(department)) {
                if (!s.getDepartment().equalsIgnoreCase(department)) {
                    continue;
                }
            }
            if (ValidationUtil.isNotBlank(semesterFilter) && !"All Semesters".equalsIgnoreCase(semesterFilter)) {
                try {
                    int targetSem = Integer.parseInt(semesterFilter.replace("Semester ", "").trim());
                    if (s.getSemester() != targetSem) {
                        continue;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore unrecognized filter text.
                }
            }
            if (ValidationUtil.isNotBlank(typeFilter) && !"All Types".equalsIgnoreCase(typeFilter)) {
                if (!s.getStudentType().equalsIgnoreCase(typeFilter)) {
                    continue;
                }
            }
            filtered.add(s);
        }
        return filtered;
    }

    @Override
    public int getTotalStudentCount() {
        return dbManager.getAllStudents().size();
    }

    public int countByType(String studentType) {
        int count = 0;
        for (Student s : dbManager.getAllStudents()) {
            if (s.getStudentType().equalsIgnoreCase(studentType)) {
                count++;
            }
        }
        return count;
    }

    public List<Student> getRecentStudents(int limit) {
        List<Student> all = dbManager.getAllStudents();
        List<Student> recent = new ArrayList<>();
        int start = Math.max(0, all.size() - limit);
        for (int i = all.size() - 1; i >= start; i--) {
            recent.add(all.get(i));
        }
        return recent;
    }

    public List<String> getAvailableDepartments() {
        Set<String> depts = new LinkedHashSet<>();
        depts.add("Computer Science & Engineering");
        depts.add("Electrical & Electronic Engineering");
        depts.add("Software Engineering");
        depts.add("Business Administration");
        depts.add("Civil Engineering");
        depts.add("Mathematics & Physics");
        for (Student s : dbManager.getAllStudents()) {
            depts.add(s.getDepartment());
        }
        return new ArrayList<>(depts);
    }
}
