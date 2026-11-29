package com.studentmanagement.ui;

import com.studentmanagement.database.DatabaseInitializer;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.service.AuthService;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.util.UIHelper;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * Application login screen supporting role-based authentication for Administrators and Students.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final StudentService studentService;
    private final ResultService resultService;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordCheck;
    private JLabel errorLabel;

    public LoginFrame(AuthService authService, StudentService studentService, ResultService resultService) {
        this.authService = authService;
        this.studentService = studentService;
        this.resultService = resultService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Student Management System - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 500);
        setMinimumSize(new Dimension(760, 460));
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        setContentPane(root);

        // Left Brand Panel
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(UIHelper.NAVY_DARK);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(new EmptyBorder(48, 36, 48, 36));

        JLabel logoLabel = new JLabel(UIHelper.createIcon(UIHelper.IconType.LOGO, 54, new Color(96, 165, 250)));
        logoLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel appTitle = new JLabel("<html>Student<br>Management<br>System</html>");
        appTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28));
        appTitle.setForeground(Color.WHITE);
        appTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>CSE Object-Oriented Programming<br>Java Swing Desktop Application</html>");
        subtitle.setFont(UIHelper.FONT_SUBTITLE);
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel demoBox = new JPanel();
        demoBox.setBackground(UIHelper.NAVY_SURFACE);
        demoBox.setLayout(new BoxLayout(demoBox, BoxLayout.Y_AXIS));
        demoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        demoBox.setAlignmentX(LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(340, 120));

        JLabel demoHeader = new JLabel("Demo Accounts");
        demoHeader.setFont(UIHelper.FONT_BODY_BOLD);
        demoHeader.setForeground(new Color(147, 197, 253));

        JLabel adminHint = new JLabel("Admin   :  admin  /  admin123");
        adminHint.setFont(UIHelper.FONT_SMALL);
        adminHint.setForeground(new Color(226, 232, 240));

        JLabel studentHint = new JLabel("Student :  CSE-2023-001  /  " + DatabaseInitializer.DEFAULT_STUDENT_PASSWORD);
        studentHint.setFont(UIHelper.FONT_SMALL);
        studentHint.setForeground(new Color(226, 232, 240));

        demoBox.add(demoHeader);
        demoBox.add(Box.createVerticalStrut(6));
        demoBox.add(adminHint);
        demoBox.add(Box.createVerticalStrut(4));
        demoBox.add(studentHint);

        brandPanel.add(logoLabel);
        brandPanel.add(Box.createVerticalStrut(18));
        brandPanel.add(appTitle);
        brandPanel.add(Box.createVerticalStrut(12));
        brandPanel.add(subtitle);
        brandPanel.add(Box.createVerticalGlue());
        brandPanel.add(demoBox);

        // Right Login Form Panel
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(new EmptyBorder(48, 40, 48, 40));

        JPanel formBody = new JPanel();
        formBody.setOpaque(false);
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));

        JLabel signInTitle = new JLabel("Welcome Back");
        signInTitle.setFont(UIHelper.FONT_PAGE_TITLE);
        signInTitle.setForeground(UIHelper.TEXT_DARK);
        signInTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel signInSub = new JLabel("Sign in with your Admin username or Student ID");
        signInSub.setFont(UIHelper.FONT_SUBTITLE);
        signInSub.setForeground(UIHelper.TEXT_MUTED);
        signInSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLabel = UIHelper.createFormLabel("Username / Student ID");
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        usernameField = UIHelper.createTextField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel passLabel = UIHelper.createFormLabel("Password");
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        passwordField = UIHelper.createPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        char defaultEchoChar = passwordField.getEchoChar();

        showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setFont(UIHelper.FONT_SMALL);
        showPasswordCheck.setForeground(UIHelper.TEXT_MUTED);
        showPasswordCheck.setBackground(Color.WHITE);
        showPasswordCheck.setFocusPainted(false);
        showPasswordCheck.setAlignmentX(LEFT_ALIGNMENT);
        showPasswordCheck.addActionListener(e -> {
            passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : defaultEchoChar);
        });

        errorLabel = new JLabel(" ");
        errorLabel.setFont(UIHelper.FONT_SMALL);
        errorLabel.setForeground(UIHelper.ERROR_RED);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginButton = UIHelper.createPrimaryButton("Sign In");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(LEFT_ALIGNMENT);

        loginButton.addActionListener(e -> handleLogin());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> handleLogin());

        formBody.add(signInTitle);
        formBody.add(Box.createVerticalStrut(4));
        formBody.add(signInSub);
        formBody.add(Box.createVerticalStrut(26));
        formBody.add(userLabel);
        formBody.add(Box.createVerticalStrut(6));
        formBody.add(usernameField);
        formBody.add(Box.createVerticalStrut(16));
        formBody.add(passLabel);
        formBody.add(Box.createVerticalStrut(6));
        formBody.add(passwordField);
        formBody.add(Box.createVerticalStrut(8));
        formBody.add(showPasswordCheck);
        formBody.add(Box.createVerticalStrut(10));
        formBody.add(errorLabel);
        formBody.add(Box.createVerticalStrut(12));
        formBody.add(loginButton);

        formContainer.add(formBody, BorderLayout.CENTER);

        root.add(brandPanel);
        root.add(formContainer);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            UserAccount account = authService.authenticate(username, password);
            errorLabel.setText(" ");

            if (account.isAdmin()) {
                AdminDashboard adminDashboard = new AdminDashboard(
                        account, authService, studentService, resultService);
                adminDashboard.setVisible(true);
                dispose();
            } else {
                Student student = studentService.getStudentById(account.getLinkedStudentId());
                if (student == null) {
                    errorLabel.setText("Student profile linked to this account was not found.");
                    return;
                }
                StudentDashboard studentDashboard = new StudentDashboard(
                        student, authService, studentService, resultService);
                studentDashboard.setVisible(true);
                dispose();
            }
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (Exception ex) {
            UIHelper.showError(this, "Login failed due to a system error: " + ex.getMessage());
        }
    }
}
