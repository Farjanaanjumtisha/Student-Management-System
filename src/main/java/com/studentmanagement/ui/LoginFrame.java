package com.studentmanagement.ui;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;

import javax.swing.*;
import java.awt.*;

/**
 * Login screen — simple two-panel design.
 * Checks credentials against DataStore and opens the correct dashboard.
 */
public class LoginFrame extends JFrame {

    private final DataStore      dataStore;
    private final StudentService studentService;
    private final ResultService  resultService;

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;

    // Colors used in this frame
    private static final Color NAVY   = new Color(25, 55, 109);
    private static final Color BLUE   = new Color(37, 99, 235);
    private static final Color BG     = new Color(245, 247, 250);
    private static final Color MUTED  = new Color(100, 116, 139);
    private static final Color RED    = new Color(220, 38, 38);

    public LoginFrame(DataStore dataStore, StudentService studentService, ResultService resultService) {
        this.dataStore      = dataStore;
        this.studentService = studentService;
        this.resultService  = resultService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Student Management System - Login");
        setSize(780, 460);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2)); // two equal columns

        // ── Left panel: brand info ───────────────────────────────────────────
        JPanel left = new JPanel();
        left.setBackground(NAVY);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(50, 36, 50, 36));

        JLabel appTitle = new JLabel("<html><b>Student</b><br>Management<br>System</html>");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appTitle.setForeground(Color.WHITE);
        appTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><br>CSE OOP Laboratory<br>Java Swing Project</html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        // Demo credentials box
        JPanel hints = new JPanel();
        hints.setBackground(new Color(30, 55, 100));
        hints.setLayout(new BoxLayout(hints, BoxLayout.Y_AXIS));
        hints.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        hints.setMaximumSize(new Dimension(300, 90));
        hints.setAlignmentX(LEFT_ALIGNMENT);
        JLabel hintTitle = new JLabel("Demo Accounts:");
        hintTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        hintTitle.setForeground(new Color(147, 197, 253));
        JLabel adminHint = new JLabel("Admin   : admin / admin123");
        JLabel stuHint   = new JLabel("Student : CSE-2023-001 / student123");
        for (JLabel lbl : new JLabel[]{ adminHint, stuHint }) {
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lbl.setForeground(new Color(226, 232, 240));
        }
        hints.add(hintTitle);
        hints.add(Box.createVerticalStrut(6));
        hints.add(adminHint);
        hints.add(stuHint);

        left.add(appTitle);
        left.add(subtitle);
        left.add(Box.createVerticalGlue());
        left.add(hints);

        // ── Right panel: login form ───────────────────────────────────────────
        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(BorderFactory.createEmptyBorder(50, 40, 50, 40));

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcome.setForeground(NAVY);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in with your username or Student ID");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleField(usernameField);

        passwordField = new JPasswordField();
        styleField(passwordField);
        char defaultEcho = passwordField.getEchoChar();

        JCheckBox showPass = new JCheckBox("Show password");
        showPass.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        showPass.setForeground(MUTED);
        showPass.setBackground(Color.WHITE);
        showPass.setFocusPainted(false);
        showPass.setAlignmentX(LEFT_ALIGNMENT);
        showPass.addActionListener(e ->
                passwordField.setEchoChar(showPass.isSelected() ? (char) 0 : defaultEcho));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(RED);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginBtn.setBackground(BLUE);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        // Allow Enter key to trigger login
        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> handleLogin());
        loginBtn.addActionListener(e -> handleLogin());

        right.add(welcome);
        right.add(Box.createVerticalStrut(4));
        right.add(sub);
        right.add(Box.createVerticalStrut(24));
        right.add(makeLabel("Username / Student ID"));
        right.add(Box.createVerticalStrut(5));
        right.add(usernameField);
        right.add(Box.createVerticalStrut(14));
        right.add(makeLabel("Password"));
        right.add(Box.createVerticalStrut(5));
        right.add(passwordField);
        right.add(Box.createVerticalStrut(6));
        right.add(showPass);
        right.add(Box.createVerticalStrut(6));
        right.add(errorLabel);
        right.add(Box.createVerticalStrut(10));
        right.add(loginBtn);

        add(left);
        add(right);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        String[] result = dataStore.authenticate(username, password);
        if (result == null) {
            errorLabel.setText("Incorrect username or password.");
            return;
        }

        String role      = result[0]; // "ADMIN" or "STUDENT"
        String studentId = result[1];

        if ("ADMIN".equals(role)) {
            new AdminDashboard(dataStore, studentService, resultService).setVisible(true);
        } else {
            Student student = studentService.findById(studentId);
            if (student == null) {
                errorLabel.setText("Student profile not found. Contact admin.");
                return;
            }
            new StudentDashboard(student, dataStore, studentService, resultService).setVisible(true);
        }

        dispose(); // close login window
    }

    // ── Small helper methods ──────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(30, 41, 59));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }
}
