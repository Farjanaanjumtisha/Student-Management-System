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

// Handles reading and writing data to text files in the database/ folder
public class DataStore {

    private static final String FOLDER = "database";
    private static final String STUDENTS_FILE = FOLDER + "/students.txt";
    private static final String RESULTS_FILE = FOLDER + "/results.txt";
    private static final String USERS_FILE = FOLDER + "/users.txt";

    private List<Student> students = new ArrayList<>();
    private List<Result> results = new ArrayList<>();
    private List<String[]> users = new ArrayList<>();

    public List<Student> getStudents() {
        return students;
    }

    public List<Result> getResults() {
        return results;
    }

    public List<String[]> getUsers() {
        return users;
    }

    public void loadData() {
        new File(FOLDER).mkdirs();
        loadStudents();
        loadResults();
        loadUsers();

        if (students.isEmpty()) {
            seedSampleData();
        }
    }

    // Returns [role, studentId] if login succeeds, or null if invalid
    public String[] authenticate(String username, String password) {
        for (int i = 0; i < users.size(); i++) {
            String[] user = users.get(i);
            if (user[0].equalsIgnoreCase(username) && user[1].equals(password)) {
                return new String[]{ user[2], user[3] };
            }
        }
        return null;
    }

    public void addUser(String username, String password, String role, String studentId) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i)[0].equalsIgnoreCase(username)) {
                return;
            }
        }
        users.add(new String[]{ username, password, role, studentId });
        saveUsers();
    }

    public void saveStudents() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter(STUDENTS_FILE));
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                out.println(s.getStudentId() + "|" + s.getStudentType() + "|"
                        + s.getFullName() + "|" + s.getEmail() + "|"
                        + s.getPhone() + "|" + s.getDepartment() + "|"
                        + s.getSemester() + "|" + s.getProgramDetail());
            }
            out.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving students: " + e.getMessage());
        }
    }

    public void saveResults() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter(RESULTS_FILE));
            for (int i = 0; i < results.size(); i++) {
                Result r = results.get(i);
                out.println(r.getResultId() + "|" + r.getStudentId() + "|"
                        + r.getCourseCode() + "|" + r.getCourseName() + "|"
                        + r.getSemester() + "|" + r.getMarks() + "|"
                        + r.getGrade() + "|" + r.getGradePoint());
            }
            out.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving results: " + e.getMessage());
        }
    }

    public void saveUsers() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter(USERS_FILE));
            for (int i = 0; i < users.size(); i++) {
                String[] u = users.get(i);
                out.println(u[0] + "|" + u[1] + "|" + u[2] + "|" + u[3]);
            }
            out.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving users: " + e.getMessage());
        }
    }

    private void loadStudents() {
        File file = new File(STUDENTS_FILE);
        if (!file.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 8) continue;

                String id = p[0];
                String type = p[1];
                String name = p[2];
                String email = p[3];
                String phone = p[4];
                String dept = p[5];
                int semester = Integer.parseInt(p[6]);
                String detail = p[7];

                if (type.equals("Postgraduate")) {
                    students.add(new PostgraduateStudent(id, name, email, phone, dept, semester, detail));
                } else {
                    students.add(new UndergraduateStudent(id, name, email, phone, dept, semester, detail));
                }
            }
            sc.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading students: " + e.getMessage());
        }
    }

    private void loadResults() {
        File file = new File(RESULTS_FILE);
        if (!file.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 8) continue;

                int resultId = Integer.parseInt(p[0]);
                String studentId = p[1];
                String code = p[2];
                String name = p[3];
                int semester = Integer.parseInt(p[4]);
                double marks = Double.parseDouble(p[5]);
                String grade = p[6];
                double gp = Double.parseDouble(p[7]);

                results.add(new Result(resultId, studentId, code, name, semester, marks, grade, gp));
            }
            sc.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading results: " + e.getMessage());
        }
    }

    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length >= 4) {
                    users.add(new String[]{ p[0], p[1], p[2], p[3] });
                }
            }
            sc.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading users: " + e.getMessage());
        }
    }

    private void seedSampleData() {
        users.add(new String[]{ "admin", "admin123", "ADMIN", "" });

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

        addSampleResult(1, "CSE-2023-001", "CSE-201", "Object-Oriented Programming", 4, 88.0);
        addSampleResult(2, "CSE-2023-001", "CSE-203", "Data Structures", 4, 76.5);
        addSampleResult(3, "CSE-2023-002", "CSE-201", "Object-Oriented Programming", 4, 92.0);
        addSampleResult(4, "EEE-2022-010", "EEE-301", "Digital Electronics", 6, 71.0);
        addSampleResult(5, "MSC-2025-001", "CSE-501", "Advanced Machine Learning", 2, 85.0);

        saveStudents();
        saveResults();
        saveUsers();
    }

    private void addSampleStudent(Student s) {
        students.add(s);
        users.add(new String[]{ s.getStudentId(), "student123", "STUDENT", s.getStudentId() });
    }

    private void addSampleResult(int id, String sid, String code, String name, int sem, double marks) {
        results.add(new Result(id, sid, code, name, sem, marks,
                GradeCalculator.getGrade(marks), GradeCalculator.getGradePoint(marks)));
    }
}
