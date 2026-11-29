package com.studentmanagement.database;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.model.UserAccount.Role;
import com.studentmanagement.service.GradeCalculator;

/**
 * Initializes the application storage and seeds initial sample data only when
 * no existing records are present. Existing saved records are always preserved.
 */
public class DatabaseInitializer {

    public static final String DEFAULT_STUDENT_PASSWORD = "student123";

    private final DatabaseManager dbManager;

    public DatabaseInitializer(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Loads existing data and seeds default admin/sample records on first launch.
     */
    public void initialize() {
        dbManager.loadAll();

        // Ensure default administrator account always exists if user list is empty.
        if (dbManager.getAllUsers().isEmpty()) {
            dbManager.insertUserIfAbsent(new UserAccount("admin", "admin123", Role.ADMIN, ""));
        }

        // Seed realistic demonstration records only when the student table is completely empty.
        if (dbManager.getAllStudents().isEmpty()) {
            seedSampleStudents();
            seedSampleResults();
        }
    }

    private void seedSampleStudents() {
        Student[] samples = {
                new UndergraduateStudent(
                        "CSE-2023-001", "Aarav Rahman", "aarav.rahman@university.edu",
                        "+880-1711-234501", "Computer Science & Engineering", 4, "Software Engineering"),
                new UndergraduateStudent(
                        "CSE-2023-002", "Nusrat Jahan", "nusrat.jahan@university.edu",
                        "+880-1711-234502", "Computer Science & Engineering", 4, "Data Science & AI"),
                new UndergraduateStudent(
                        "EEE-2022-014", "Tanvir Ahmed", "tanvir.ahmed@university.edu",
                        "+880-1812-345603", "Electrical & Electronic Engineering", 6, "Power Systems"),
                new UndergraduateStudent(
                        "BBA-2024-009", "Maliha Chowdhury", "maliha.c@university.edu",
                        "+880-1913-456704", "Business Administration", 2, "Finance & Banking"),
                new PostgraduateStudent(
                        "MSC-2025-001", "Farhan Kabir", "farhan.kabir@university.edu",
                        "+880-1614-567805", "Computer Science & Engineering", 2, "Federated Learning Privacy"),
                new PostgraduateStudent(
                        "MSC-2025-004", "Samira Tasnim", "samira.tasnim@university.edu",
                        "+880-1515-678906", "Software Engineering", 1, "Automated Software Testing")
        };

        for (Student s : samples) {
            dbManager.insertStudent(s);
            dbManager.insertUserIfAbsent(new UserAccount(
                    s.getStudentId(), DEFAULT_STUDENT_PASSWORD, Role.STUDENT, s.getStudentId()));
        }
    }

    private void seedSampleResults() {
        addSeedResult("CSE-2023-001", "CSE-201", "Object-Oriented Programming", 4, 88.0);
        addSeedResult("CSE-2023-001", "CSE-203", "Data Structures & Algorithms", 4, 81.5);
        addSeedResult("CSE-2023-001", "MAT-201", "Discrete Mathematics", 4, 74.0);

        addSeedResult("CSE-2023-002", "CSE-201", "Object-Oriented Programming", 4, 92.0);
        addSeedResult("CSE-2023-002", "CSE-205", "Database Management Systems", 4, 79.0);

        addSeedResult("EEE-2022-014", "EEE-301", "Digital Signal Processing", 6, 72.0);
        addSeedResult("EEE-2022-014", "EEE-305", "Microprocessor Interfacing", 6, 67.5);

        addSeedResult("BBA-2024-009", "BBA-102", "Principles of Accounting", 2, 76.0);
        addSeedResult("MSC-2025-001", "CSE-501", "Advanced Machine Learning", 2, 85.0);
        addSeedResult("MSC-2025-004", "SWE-502", "Software Architecture & Quality", 1, 78.0);
    }

    private void addSeedResult(String studentId, String courseCode, String courseName,
                               int semester, double marks) {
        GradeCalculator.GradeEvaluation eval = GradeCalculator.evaluate(marks);
        dbManager.insertResult(new Result(
                0, studentId, courseCode, courseName, semester, marks,
                eval.getLetterGrade(), eval.getGradePoint()));
    }
}
