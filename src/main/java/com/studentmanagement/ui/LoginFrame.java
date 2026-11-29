package com.studentmanagement.ui;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Login window for Admin and Students
public class LoginFrame extends JFrame {

    private DataStore dataStore;
    private StudentService studentService;
    private ResultService resultService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginFrame(DataStore dataStore, StudentService studentService, ResultService resultService) {
        this.dataStore = dataStore;
        this.studentService = studentService;
        this.resultService = resultService;
        initUI();
    }

    private void initUI() {
        setTitle("Student Management System - Login");
        setSize(680, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left side: project info
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(new Color(30, 60, 114));
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel courseLabel = new JLabel("CSE OOP Laboratory Project");
        courseLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        courseLabel.setForeground(new Color(200, 215, 240));
        courseLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel demoTitle = new JLabel("Demo Accounts:");
        demoTitle.setFont(new Font("Arial", Font.BOLD, 12));
        demoTitle.setForeground(Color.WHITE);
        demoTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel adminDemo = new JLabel("Admin: admin / admin123");
        adminDemo.setFont(new Font("Arial", Font.PLAIN, 12));
        adminDemo.setForeground(new Color(220, 230, 245));
        adminDemo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel studentDemo = new JLabel("Student: CSE-2023-001 / student123");
        studentDemo.setFont(new Font("Arial", Font.PLAIN, 12));
        studentDemo.setForeground(new Color(220, 230, 245));
        studentDemo.setAlignmentX(LEFT_ALIGNMENT);

        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(courseLabel);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(demoTitle);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(adminDemo);
        leftPanel.add(Box.createVerticalStrut(3));
        leftPanel.add(studentDemo);

        // Right side: login form
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 35, 40, 35));

        JLabel heading = new JLabel("Sign In");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(new Color(30, 60, 114));
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username or Student ID:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 12));
        userLabel.setAlignmentX(LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 12));
        passLabel.setAlignmentX(LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setBackground(Color.WHITE);
        showPassword.setFont(new Font("Arial", Font.PLAIN, 11));
        showPassword.setAlignmentX(LEFT_ALIGNMENT);
        char defaultEcho = passwordField.getEchoChar();
        showPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (showPassword.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar(defaultEcho);
                }
            }
        });

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(30, 100, 200));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 13));
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        rightPanel.add(heading);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(userLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(12));
        rightPanel.add(passLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(passwordField);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(showPassword);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(errorLabel);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(loginButton);

        add(leftPanel);
        add(rightPanel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        String[] auth = dataStore.authenticate(username, password);
        if (auth == null) {
            errorLabel.setText("Invalid username or password.");
            return;
        }

        String role = auth[0];
        String studentId = auth[1];

        if (role.equals("ADMIN")) {
            AdminDashboard admin = new AdminDashboard(dataStore, studentService, resultService);
            admin.setVisible(true);
        } else {
            Student student = studentService.findById(studentId);
            if (student == null) {
                errorLabel.setText("Student record not found.");
                return;
            }
            StudentDashboard portal = new StudentDashboard(student, dataStore, studentService, resultService);
            portal.setVisible(true);
        }

        dispose();
    }
}
