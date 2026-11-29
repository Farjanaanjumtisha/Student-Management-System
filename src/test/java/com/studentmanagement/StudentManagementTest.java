package com.studentmanagement;

import com.studentmanagement.database.DatabaseInitializer;
import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.service.AuthService;
import com.studentmanagement.service.GradeCalculator;
import com.studentmanagement.service.ResultOperations;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentOperations;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.AdminDashboard;
import com.studentmanagement.ui.LoginFrame;
import com.studentmanagement.ui.StudentDashboard;
import com.studentmanagement.ui.dialogs.AddResultDialog;
import com.studentmanagement.ui.dialogs.AddStudentDialog;
import com.studentmanagement.ui.dialogs.EditResultDialog;
import com.studentmanagement.ui.dialogs.EditStudentDialog;
import com.studentmanagement.ui.dialogs.StudentDetailsDialog;
import com.studentmanagement.util.ValidationUtil;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Self-contained automated verification suite for OOP behavior, validation,
 * CRUD operations, grade calculations, persistence across restarts, and Swing UI construction.
 */
public class StudentManagementTest {

    private static int passed = 0;

    public static void main(String[] args) throws IOException {
        Path tempDbDir = Files.createTempDirectory("sms_test_db_");
        try {
            runAllTests(tempDbDir);
            System.out.println("ALL TESTS PASSED (" + passed + " assertions verified).");
        } finally {
            deleteRecursively(tempDbDir);
        }
    }

    private static void runAllTests(Path tempDbDir) {
        // 1. OOP Inheritance & Polymorphism
        Student ug = new UndergraduateStudent(
                "UG-101", "Test Undergrad", "ug@uni.edu", "+8801711000111", "CSE", 3, "AI Track");
        Student pg = new PostgraduateStudent(
                "PG-201", "Test Postgrad", "pg@uni.edu", "+8801711000222", "CSE", 2, "NLP Thesis");

        assertEquals("Undergraduate", ug.getStudentType(), "Undergraduate polymorphic type");
        assertEquals("Postgraduate", pg.getStudentType(), "Postgraduate polymorphic type");
        assertTrue(ug.getAcademicDetails().contains("AI Track"), "UG academic details");
        assertTrue(pg.getAcademicDetails().contains("NLP Thesis"), "PG academic details");

        // 2. Encapsulation Validation
        assertThrows(IllegalArgumentException.class,
                () -> ug.setEmail("invalid-email"),
                "Encapsulated setter rejects invalid email");
        assertThrows(IllegalArgumentException.class,
                () -> ug.setSemester(15),
                "Encapsulated setter rejects out-of-range semester");

        // 3. Grade Calculator Boundary Rules
        assertEquals("A+", GradeCalculator.calculateLetterGrade(100.0), "Marks 100 -> A+");
        assertEquals("A+", GradeCalculator.calculateLetterGrade(80.0), "Marks 80 -> A+");
        assertEquals("A", GradeCalculator.calculateLetterGrade(75.0), "Marks 75 -> A");
        assertEquals("D", GradeCalculator.calculateLetterGrade(40.0), "Marks 40 -> D");
        assertEquals("F", GradeCalculator.calculateLetterGrade(39.5), "Marks 39.5 -> F");
        assertEquals(4.00, GradeCalculator.calculateGradePoint(85.0), "Marks 85 -> 4.00");
        assertEquals(0.00, GradeCalculator.calculateGradePoint(25.0), "Marks 25 -> 0.00");
        assertThrows(IllegalArgumentException.class,
                () -> GradeCalculator.evaluate(-5.0),
                "Negative marks rejected");
        assertThrows(IllegalArgumentException.class,
                () -> GradeCalculator.evaluate(101.0),
                "Marks above 100 rejected");

        // 4. Database Initialization & Services (using Interface references -> Abstraction)
        DatabaseManager db1 = new DatabaseManager(tempDbDir.toString());
        new DatabaseInitializer(db1).initialize();
        StudentOperations studentOps = new StudentService(db1);
        ResultOperations resultOps = new ResultService(db1);
        AuthService authService = new AuthService(db1);

        int initialCount = studentOps.getTotalStudentCount();
        assertTrue(initialCount >= 6, "Initial sample students seeded");

        // 5. Register Student + Reject Duplicate ID
        studentOps.registerStudent(ug);
        assertEquals(initialCount + 1, studentOps.getTotalStudentCount(), "Student count incremented");
        assertThrows(IllegalArgumentException.class,
                () -> studentOps.registerStudent(new UndergraduateStudent(
                        "ug-101", "Duplicate", "dup@uni.edu", "01711000999", "CSE", 1, "General")),
                "Duplicate Student ID (case-insensitive) rejected");

        // 6. Update & Search Student
        ug.setFullName("Updated Undergrad");
        studentOps.updateStudent(ug);
        assertEquals("Updated Undergrad", studentOps.getStudentById("UG-101").getFullName(), "Student updated");
        assertTrue(!studentOps.searchStudents("Updated").isEmpty(), "Search by name returns match");
        assertTrue(studentOps.searchStudents("NONEXISTENT_XYZ").isEmpty(), "Unmatched search returns empty list");

        // 7. Result CRUD + Nonexistent Student Rejection + GPA Calculation
        assertThrows(IllegalArgumentException.class,
                () -> resultOps.addResult("NO-SUCH-ID", "CSE-101", "Intro", 1, 80.0),
                "Reject result for nonexistent student");

        Result r1 = resultOps.addResult("UG-101", "CSE-101", "Programming", 3, 85.0);
        Result r2 = resultOps.addResult("UG-101", "MAT-101", "Calculus", 3, 70.0);
        assertEquals("A+", r1.getGrade(), "Result 1 auto-grade");
        assertEquals("A-", r2.getGrade(), "Result 2 auto-grade");
        assertEquals(3.75, resultOps.calculateGpa("UG-101"), "GPA calculation (4.00 + 3.50)/2");

        resultOps.updateResult(r2.getResultId(), "MAT-101", "Calculus", 3, 75.0);
        assertEquals(3.875, resultOps.calculateGpa("UG-101"), "GPA recalculated after marks update");

        // 8. Persistence Across Restart (fresh DatabaseManager loading same directory)
        DatabaseManager db2 = new DatabaseManager(tempDbDir.toString());
        new DatabaseInitializer(db2).initialize();
        StudentOperations studentOps2 = new StudentService(db2);
        ResultOperations resultOps2 = new ResultService(db2);

        Student persistedUg = studentOps2.getStudentById("UG-101");
        assertTrue(persistedUg != null, "Registered student persisted across restart");
        assertEquals("Updated Undergrad", persistedUg.getFullName(), "Updated name persisted across restart");
        assertEquals(2, resultOps2.getResultsByStudentId("UG-101").size(), "Results persisted across restart");

        // 9. Safe Cascade Delete (only deletes target student's results)
        int beforeResults = resultOps2.getTotalResultCount();
        int removedResults = studentOps2.deleteStudent("UG-101");
        assertEquals(2, removedResults, "Deleted 2 results belonging to UG-101");
        assertEquals(beforeResults - 2, resultOps2.getTotalResultCount(), "Unrelated results preserved");
        assertTrue(studentOps2.getStudentById("UG-101") == null, "Deleted student no longer exists");

        // 10. Authentication
        AuthService auth2 = new AuthService(db2);
        UserAccount admin = auth2.authenticate("admin", "admin123");
        assertTrue(admin.isAdmin(), "Admin authentication succeeded");
        UserAccount studentUser = auth2.authenticate("CSE-2023-001", DatabaseInitializer.DEFAULT_STUDENT_PASSWORD);
        assertTrue(!studentUser.isAdmin(), "Student authentication succeeded");
        assertThrows(IllegalArgumentException.class,
                () -> auth2.authenticate("admin", "wrongpass"),
                "Invalid password rejected");

        // 11. ValidationUtil checks
        assertTrue(ValidationUtil.validateStudentInput(
                "CSE-2026-01", "Jane Doe", "jane@uni.edu", "+8801711223344", "CSE", "4") == null,
                "Valid student input accepted");
        assertTrue(ValidationUtil.validateStudentInput(
                "!", "Jane Doe", "bad-email", "12", "Select Department", "99") != null,
                "Invalid student input rejected");
        assertTrue(ValidationUtil.validateResultInput(
                "CSE-2023-001", "CSE-201", "OOP Lab", "4", "88.5") == null,
                "Valid result input accepted");
        assertTrue(ValidationUtil.validateResultInput(
                "CSE-2023-001", "BAD", "X", "0", "150") != null,
                "Invalid result input rejected");

        // 12. Swing UI Smoke Test (frames and all modal dialogs)
        if (!GraphicsEnvironment.isHeadless()) {
            StudentService ss2 = new StudentService(db2);
            ResultService rs2 = new ResultService(db2);
            LoginFrame loginFrame = new LoginFrame(auth2, ss2, rs2);
            AdminDashboard adminDash = new AdminDashboard(admin, auth2, ss2, rs2);
            Student s = ss2.getStudentById("CSE-2023-001");
            StudentDashboard studentDash = new StudentDashboard(s, auth2, ss2, rs2);

            AddStudentDialog addStudentDlg = new AddStudentDialog(adminDash, ss2, () -> {});
            EditStudentDialog editStudentDlg = new EditStudentDialog(adminDash, ss2, s, () -> {});
            StudentDetailsDialog detailsDlg = new StudentDetailsDialog(adminDash, s, rs2);
            AddResultDialog addResultDlg = new AddResultDialog(adminDash, ss2, rs2, () -> {});
            List<Result> sampleResults = rs2.getResultsByStudentId("CSE-2023-001");
            EditResultDialog editResultDlg = new EditResultDialog(adminDash, rs2, sampleResults.get(0), () -> {});

            addStudentDlg.dispose();
            editStudentDlg.dispose();
            detailsDlg.dispose();
            addResultDlg.dispose();
            editResultDlg.dispose();
            loginFrame.dispose();
            adminDash.dispose();
            studentDash.dispose();
            passed++;
        } else {
            System.out.println("Note: Headless environment detected; skipped JFrame instantiation smoke test.");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("FAILED (" + message + "): expected=" + expected + ", actual=" + actual);
        }
        passed++;
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 1e-6) {
            throw new AssertionError("FAILED (" + message + "): expected=" + expected + ", actual=" + actual);
        }
        passed++;
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                passed++;
                return;
            }
            throw new AssertionError("FAILED (" + message + "): unexpected exception " + t);
        }
        throw new AssertionError("FAILED (" + message + "): expected " + expectedType.getSimpleName() + " but none thrown");
    }

    private static void deleteRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        List<Path> paths = Files.walk(dir).sorted(Comparator.reverseOrder()).toList();
        for (Path p : paths) {
            Files.deleteIfExists(p);
        }
    }
}
