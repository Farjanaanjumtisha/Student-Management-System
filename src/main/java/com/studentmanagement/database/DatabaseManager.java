package com.studentmanagement.database;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.model.UserAccount.Role;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages persistent storage of Students, Academic Results, and User Accounts
 * using structured UTF-8 CSV files inside the {@code database/} directory.
 *
 * <p>Uses atomic temporary-file writes and enforces unique student IDs and
 * foreign-key integrity between students and results.
 */
public class DatabaseManager {

    private static final String STUDENTS_HEADER =
            "student_id,student_type,full_name,email,phone,department,semester,program_detail";
    private static final String RESULTS_HEADER =
            "result_id,student_id,course_code,course_name,semester,marks,grade,grade_point";
    private static final String USERS_HEADER =
            "username,password,role,linked_student_id";

    private final Path databaseDir;
    private final Path studentsFile;
    private final Path resultsFile;
    private final Path usersFile;

    private final List<Student> students = new ArrayList<>();
    private final List<Result> results = new ArrayList<>();
    private final List<UserAccount> users = new ArrayList<>();
    private int nextResultId = 1;

    public DatabaseManager() {
        this("database");
    }

    public DatabaseManager(String directoryPath) {
        this.databaseDir = Paths.get(directoryPath);
        this.studentsFile = databaseDir.resolve("students.csv");
        this.resultsFile = databaseDir.resolve("results.csv");
        this.usersFile = databaseDir.resolve("users.csv");
    }

    public Path getDatabaseDir() {
        return databaseDir;
    }

    public synchronized void ensureStorageExists() {
        try {
            if (!Files.exists(databaseDir)) {
                Files.createDirectories(databaseDir);
            }
            if (!Files.exists(studentsFile)) {
                writeLinesAtomically(studentsFile, Collections.singletonList(STUDENTS_HEADER));
            }
            if (!Files.exists(resultsFile)) {
                writeLinesAtomically(resultsFile, Collections.singletonList(RESULTS_HEADER));
            }
            if (!Files.exists(usersFile)) {
                writeLinesAtomically(usersFile, Collections.singletonList(USERS_HEADER));
            }
        } catch (IOException ex) {
            throw new DatabaseException("Failed to initialize database storage directory.", ex);
        }
    }

    public synchronized void loadAll() {
        ensureStorageExists();
        loadStudents();
        loadResults();
        loadUsers();
    }

    private void loadStudents() {
        students.clear();
        List<String> lines = readAllLines(studentsFile);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            List<String> cols = parseCsvLine(line);
            if (cols.size() < 8) {
                continue;
            }
            String studentId = cols.get(0);
            String type = cols.get(1);
            String fullName = cols.get(2);
            String email = cols.get(3);
            String phone = cols.get(4);
            String department = cols.get(5);
            int semester = Integer.parseInt(cols.get(6));
            String programDetail = cols.get(7);

            Student student;
            if (PostgraduateStudent.TYPE_NAME.equalsIgnoreCase(type)) {
                student = new PostgraduateStudent(
                        studentId, fullName, email, phone, department, semester, programDetail);
            } else {
                student = new UndergraduateStudent(
                        studentId, fullName, email, phone, department, semester, programDetail);
            }
            students.add(student);
        }
    }

    private void loadResults() {
        results.clear();
        nextResultId = 1;
        List<String> lines = readAllLines(resultsFile);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            List<String> cols = parseCsvLine(line);
            if (cols.size() < 8) {
                continue;
            }
            int resultId = Integer.parseInt(cols.get(0));
            String studentId = cols.get(1);
            String courseCode = cols.get(2);
            String courseName = cols.get(3);
            int semester = Integer.parseInt(cols.get(4));
            double marks = Double.parseDouble(cols.get(5));
            String grade = cols.get(6);
            double gradePoint = Double.parseDouble(cols.get(7));

            results.add(new Result(
                    resultId, studentId, courseCode, courseName, semester, marks, grade, gradePoint));
            if (resultId >= nextResultId) {
                nextResultId = resultId + 1;
            }
        }
    }

    private void loadUsers() {
        users.clear();
        List<String> lines = readAllLines(usersFile);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            List<String> cols = parseCsvLine(line);
            if (cols.size() < 4) {
                continue;
            }
            String username = cols.get(0);
            String password = cols.get(1);
            Role role = Role.valueOf(cols.get(2).toUpperCase());
            String linkedStudentId = cols.get(3);
            users.add(new UserAccount(username, password, role, linkedStudentId));
        }
    }

    public synchronized List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public synchronized Student findStudentById(String studentId) {
        if (studentId == null) {
            return null;
        }
        String target = studentId.trim();
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(target)) {
                return student;
            }
        }
        return null;
    }

    public synchronized void insertStudent(Student student) {
        if (findStudentById(student.getStudentId()) != null) {
            throw new IllegalArgumentException(
                    "Student ID '" + student.getStudentId() + "' already exists.");
        }
        students.add(student);
        saveStudents();
    }

    public synchronized void updateStudent(Student updatedStudent) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(updatedStudent.getStudentId())) {
                students.set(i, updatedStudent);
                saveStudents();
                return;
            }
        }
        throw new IllegalArgumentException(
                "Student ID '" + updatedStudent.getStudentId() + "' was not found.");
    }

    /**
     * Deletes the student with the given ID along with only that student's academic results
     * and student login account.
     *
     * @return number of related academic results removed
     */
    public synchronized int deleteStudentCascade(String studentId) {
        int indexToRemove = -1;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(studentId)) {
                indexToRemove = i;
                break;
            }
        }
        if (indexToRemove == -1) {
            throw new IllegalArgumentException("Student ID '" + studentId + "' was not found.");
        }

        students.remove(indexToRemove);
        saveStudents();

        int removedResults = 0;
        for (int i = results.size() - 1; i >= 0; i--) {
            if (results.get(i).getStudentId().equalsIgnoreCase(studentId)) {
                results.remove(i);
                removedResults++;
            }
        }
        if (removedResults > 0) {
            saveResults();
        }

        boolean removedUser = false;
        for (int i = users.size() - 1; i >= 0; i--) {
            UserAccount account = users.get(i);
            if (!account.isAdmin() && account.getLinkedStudentId().equalsIgnoreCase(studentId)) {
                users.remove(i);
                removedUser = true;
            }
        }
        if (removedUser) {
            saveUsers();
        }

        return removedResults;
    }

    public synchronized List<Result> getAllResults() {
        return new ArrayList<>(results);
    }

    public synchronized List<Result> findResultsByStudentId(String studentId) {
        List<Result> matched = new ArrayList<>();
        if (studentId == null) {
            return matched;
        }
        String target = studentId.trim();
        for (Result result : results) {
            if (result.getStudentId().equalsIgnoreCase(target)) {
                matched.add(result);
            }
        }
        return matched;
    }

    public synchronized Result findResultById(int resultId) {
        for (Result result : results) {
            if (result.getResultId() == resultId) {
                return result;
            }
        }
        return null;
    }

    public synchronized Result insertResult(Result result) {
        if (findStudentById(result.getStudentId()) == null) {
            throw new IllegalArgumentException(
                    "Cannot save result: Student ID '" + result.getStudentId() + "' does not exist.");
        }
        // Prevent duplicate course entry in the same semester for the same student.
        for (Result existing : results) {
            if (existing.getStudentId().equalsIgnoreCase(result.getStudentId())
                    && existing.getCourseCode().equalsIgnoreCase(result.getCourseCode())
                    && existing.getSemester() == result.getSemester()) {
                throw new IllegalArgumentException(
                        "A result for " + result.getCourseCode() + " in Semester "
                                + result.getSemester() + " already exists for this student.");
            }
        }
        result.setResultId(nextResultId++);
        results.add(result);
        saveResults();
        return result;
    }

    public synchronized void updateResult(Result updatedResult) {
        if (findStudentById(updatedResult.getStudentId()) == null) {
            throw new IllegalArgumentException(
                    "Cannot update result: Student ID '" + updatedResult.getStudentId() + "' does not exist.");
        }
        for (int i = 0; i < results.size(); i++) {
            if (results.get(i).getResultId() == updatedResult.getResultId()) {
                results.set(i, updatedResult);
                saveResults();
                return;
            }
        }
        throw new IllegalArgumentException("Result record #" + updatedResult.getResultId() + " not found.");
    }

    public synchronized void deleteResult(int resultId) {
        for (int i = 0; i < results.size(); i++) {
            if (results.get(i).getResultId() == resultId) {
                results.remove(i);
                saveResults();
                return;
            }
        }
        throw new IllegalArgumentException("Result record #" + resultId + " not found.");
    }

    public synchronized List<UserAccount> getAllUsers() {
        return new ArrayList<>(users);
    }

    public synchronized UserAccount findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        String target = username.trim();
        for (UserAccount account : users) {
            if (account.getUsername().equalsIgnoreCase(target)) {
                return account;
            }
        }
        return null;
    }

    public synchronized void insertUserIfAbsent(UserAccount account) {
        if (findUserByUsername(account.getUsername()) == null) {
            users.add(account);
            saveUsers();
        }
    }

    private void saveStudents() {
        List<String> lines = new ArrayList<>();
        lines.add(STUDENTS_HEADER);
        for (Student s : students) {
            lines.add(toCsvRow(
                    s.getStudentId(),
                    s.getStudentType(),
                    s.getFullName(),
                    s.getEmail(),
                    s.getPhone(),
                    s.getDepartment(),
                    String.valueOf(s.getSemester()),
                    s.getProgramDetail()
            ));
        }
        writeLinesAtomically(studentsFile, lines);
    }

    private void saveResults() {
        List<String> lines = new ArrayList<>();
        lines.add(RESULTS_HEADER);
        for (Result r : results) {
            lines.add(toCsvRow(
                    String.valueOf(r.getResultId()),
                    r.getStudentId(),
                    r.getCourseCode(),
                    r.getCourseName(),
                    String.valueOf(r.getSemester()),
                    String.valueOf(r.getMarks()),
                    r.getGrade(),
                    String.valueOf(r.getGradePoint())
            ));
        }
        writeLinesAtomically(resultsFile, lines);
    }

    private void saveUsers() {
        List<String> lines = new ArrayList<>();
        lines.add(USERS_HEADER);
        for (UserAccount u : users) {
            lines.add(toCsvRow(
                    u.getUsername(),
                    u.getPassword(),
                    u.getRole().name(),
                    u.getLinkedStudentId()
            ));
        }
        writeLinesAtomically(usersFile, lines);
    }

    private List<String> readAllLines(Path file) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            return lines;
        } catch (IOException ex) {
            throw new DatabaseException("Failed to read file: " + file.getFileName(), ex);
        }
    }

    private void writeLinesAtomically(Path targetFile, List<String> lines) {
        Path tempFile = targetFile.resolveSibling(targetFile.getFileName() + ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            try {
                Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException fallbackEx) {
                throw new DatabaseException("Failed to save data to " + targetFile.getFileName(), fallbackEx);
            }
        }
    }

    private String toCsvRow(String... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(values[i] == null ? "" : values[i]));
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private List<String> parseCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    columns.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        columns.add(current.toString());
        return columns;
    }
}
