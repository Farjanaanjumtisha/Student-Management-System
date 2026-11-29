package com.studentmanagement.database;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.service.GradeCalculator;

import javax.swing.JOptionPane;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Saves and loads all data using simple text files inside the "database" folder.
 *
 * File format (pipe-separated):
 *   students.txt  →  id|type|name|email|phone|department|semester|programDetail
 *   results.txt   →  id|studentId|code|name|semester|marks|grade|gradePoint
 *   users.txt     →  username|password|role|studentId
 */
public class DataStore {

    private static final String DB_FOLDER    = "database";
    private static final String STUDENTS_FILE = DB_FOLDER + "/students.txt";
    private static final String RESULTS_FILE  = DB_FOLDER + "/results.txt";
    private static final String USERS_FILE    = DB_FOLDER + "/users.txt";

    // In-memory lists — services read and modify these directly
    private final List<Student>   students = new ArrayList<>();
    private final List<Result>    results  = new ArrayList<>();
    private final List<String[]>  users    = new ArrayList<>(); // [username, password, role, studentId]

    public List<Student>  getStudents() { return students; }
    public List<Result>   getResults()  { return results; }
    public List<String[]> getUsers()    { return users; }

    // ── Load data from files (called once at startup) ─────────────────────────
    public void loadData() {
        new File(DB_FOLDER).mkdirs(); // create folder if it doesn't exist

        loadStudents();
        loadResults();
        loadUsers();

        // Seed sample data only on first run (when files are empty)
        if (students.isEmpty()) {
            seedSampleData();
        }
    }

    // ── Authenticate a login attempt ──────────────────────────────────────────
    // Returns [role, linkedStudentId] if correct, or null if wrong credentials
    public String[] authenticate(String username, String password) {
        for (String[] user : users) {
            if (user[0].equalsIgnoreCase(username) && user[1].equals(password)) {
                return new String[]{ user[2], user[3] }; // [role, studentId]
            }
        }
        return null; // login failed
    }

    // ── Add a user login account ───────────────────────────────────────────────
    public void addUser(String username, String password, String role, String linkedStudentId) {
        // Don't create duplicates
        for (String[] u : users) {
            if (u[0].equalsIgnoreCase(username)) return;
        }
        users.add(new String[]{ username, password, role, linkedStudentId });
        saveUsers();
    }

    // ── Save methods ───────────────────────────────────────────────────────────

    public void saveStudents() {
        try (PrintWriter out = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student s : students) {
                out.println(join(s.getStudentId(), s.getStudentType(), s.getFullName(),
                        s.getEmail(), s.getPhone(), s.getDepartment(),
                        String.valueOf(s.getSemester()), s.getProgramDetail()));
            }
        } catch (IOException e) {
            showError("Could not save students: " + e.getMessage());
        }
    }

    public void saveResults() {
        try (PrintWriter out = new PrintWriter(new FileWriter(RESULTS_FILE))) {
            for (Result r : results) {
                out.println(join(String.valueOf(r.getResultId()), r.getStudentId(),
                        r.getCourseCode(), r.getCourseName(), String.valueOf(r.getSemester()),
                        String.valueOf(r.getMarks()), r.getGrade(),
                        String.valueOf(r.getGradePoint())));
            }
        } catch (IOException e) {
            showError("Could not save results: " + e.getMessage());
        }
    }

    public void saveUsers() {
        try (PrintWriter out = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (String[] u : users) {
                out.println(join(u[0], u[1], u[2], u[3]));
            }
        } catch (IOException e) {
            showError("Could not save users: " + e.getMessage());
        }
    }

    // ── Load methods ───────────────────────────────────────────────────────────

    private void loadStudents() {
        File file = new File(STUDENTS_FILE);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 8) continue;

                String id = p[0], type = p[1], name = p[2], email = p[3];
                String phone = p[4], dept = p[5];
                int semester = Integer.parseInt(p[6]);
                String detail = p[7];

                Student s = "Postgraduate".equals(type)
                        ? new PostgraduateStudent(id, name, email, phone, dept, semester, detail)
                        : new UndergraduateStudent(id, name, email, phone, dept, semester, detail);
                students.add(s);
            }
        } catch (IOException e) {
            showError("Could not load students: " + e.getMessage());
        }
    }

    private void loadResults() {
        File file = new File(RESULTS_FILE);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 8) continue;

                results.add(new Result(
                        Integer.parseInt(p[0]), p[1], p[2], p[3],
                        Integer.parseInt(p[4]), Double.parseDouble(p[5]),
                        p[6], Double.parseDouble(p[7])
                ));
            }
        } catch (IOException e) {
            showError("Could not load results: " + e.getMessage());
        }
    }

    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length >= 4) {
                    users.add(new String[]{ p[0], p[1], p[2], p[3] });
                }
            }
        } catch (IOException e) {
            showError("Could not load users: " + e.getMessage());
        }
    }

    // ── Seed realistic sample data on first run ───────────────────────────────
    private void seedSampleData() {
        // Default admin account
        users.add(new String[]{ "admin", "admin123", "ADMIN", "" });

        // Sample students
        addSampleStudent(new UndergraduateStudent("CSE-2023-001", "Aarav Rahman",
                "aarav@university.edu", "01711-111001", "Computer Science", 4, "Software Engineering"));
        addSampleStudent(new UndergraduateStudent("CSE-2023-002", "Nusrat Jahan",
                "nusrat@university.edu", "01711-111002", "Computer Science", 4, "Data Science"));
        addSampleStudent(new UndergraduateStudent("EEE-2022-010", "Tanvir Ahmed",
                "tanvir@university.edu", "01812-222003", "Electrical Engineering", 6, "Power Systems"));
        addSampleStudent(new PostgraduateStudent("MSC-2025-001", "Farhan Kabir",
                "farhan@university.edu", "01614-333004", "Computer Science", 2, "Machine Learning Privacy"));
        addSampleStudent(new PostgraduateStudent("MSC-2025-002", "Samira Tasnim",
                "samira@university.edu", "01515-444005", "Software Engineering", 1, "Automated Testing"));

        // Sample results
        addSampleResult("CSE-2023-001", "CSE-201", "Object-Oriented Programming", 4, 88.0);
        addSampleResult("CSE-2023-001", "CSE-203", "Data Structures", 4, 76.5);
        addSampleResult("CSE-2023-002", "CSE-201", "Object-Oriented Programming", 4, 92.0);
        addSampleResult("EEE-2022-010", "EEE-301", "Digital Electronics", 6, 71.0);
        addSampleResult("MSC-2025-001", "CSE-501", "Advanced Machine Learning", 2, 85.0);

        saveStudents();
        saveResults();
        saveUsers();
    }

    private void addSampleStudent(Student s) {
        students.add(s);
        users.add(new String[]{ s.getStudentId(), "student123", "STUDENT", s.getStudentId() });
    }

    private int nextSeedResultId = 1;

    private void addSampleResult(String sid, String code, String name, int sem, double marks) {
        results.add(new Result(nextSeedResultId++, sid, code, name, sem, marks,
                GradeCalculator.getGrade(marks), GradeCalculator.getGradePoint(marks)));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String join(String... parts) {
        return String.join("|", parts);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Storage Error", JOptionPane.ERROR_MESSAGE);
    }
}
