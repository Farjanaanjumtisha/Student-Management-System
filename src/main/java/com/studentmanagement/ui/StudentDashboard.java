package com.studentmanagement.ui;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Read-only portal for students to view their profile, results, and directory
public class StudentDashboard extends JFrame {

    private Student student;
    private DataStore dataStore;
    private StudentService studentService;
    private ResultService resultService;

    private JTextField dirSearchField;
    private DefaultTableModel dirTableModel;

    public StudentDashboard(Student student, DataStore dataStore,
                            StudentService studentService, ResultService resultService) {
        this.student = student;
        this.dataStore = dataStore;
        this.studentService = studentService;
        this.resultService = resultService;
        initUI();
    }

    private void initUI() {
        setTitle("Student Management System - Student Portal");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 60, 114));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Welcome, " + student.getFullName() + " (" + student.getStudentId() + ")");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(200, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("My Results", createResultsTab());
        tabs.addTab("Student Directory", createDirectoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createProfileTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("My Profile & Academic Details");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 20, 0));

        // Personal info
        JPanel personalPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        personalPanel.setBorder(BorderFactory.createTitledBorder("Personal Information"));
        personalPanel.setBackground(Color.WHITE);
        addFieldRow(personalPanel, "Student ID:", student.getStudentId());
        addFieldRow(personalPanel, "Full Name:", student.getFullName());
        addFieldRow(personalPanel, "Email:", student.getEmail());
        addFieldRow(personalPanel, "Phone:", student.getPhone());

        // Academic info (uses polymorphic methods on Student)
        double gpa = resultService.calculateGpa(student.getStudentId());
        int totalCourses = resultService.getByStudentId(student.getStudentId()).size();

        JPanel academicPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        academicPanel.setBorder(BorderFactory.createTitledBorder("Academic Information"));
        academicPanel.setBackground(Color.WHITE);
        addFieldRow(academicPanel, "Program Type:", student.getStudentType());
        addFieldRow(academicPanel, "Department:", student.getDepartment());
        addFieldRow(academicPanel, "Semester:", "Semester " + student.getSemester());
        addFieldRow(academicPanel, "Details:", student.getAcademicDetails());
        addFieldRow(academicPanel, "Courses Completed:", String.valueOf(totalCourses));
        addFieldRow(academicPanel, "Cumulative GPA:",
                totalCourses == 0 ? "No results yet" : String.format("%.2f / 4.00", gpa));

        cards.add(personalPanel);
        cards.add(academicPanel);
        panel.add(cards, BorderLayout.CENTER);

        JLabel note = new JLabel("Note: Contact the administrator to update your personal or academic records.");
        note.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(note, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("My Examination Results");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        List<Result> results = resultService.getByStudentId(student.getStudentId());
        double gpa = resultService.calculateGpa(student.getStudentId());

        double sumMarks = 0;
        for (int i = 0; i < results.size(); i++) {
            sumMarks += results.get(i).getMarks();
        }
        double avgMarks = results.isEmpty() ? 0 : sumMarks / results.size();

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 15, 0));
        summaryRow.add(makeSummaryBox("Courses Recorded", String.valueOf(results.size())));
        summaryRow.add(makeSummaryBox("Cumulative GPA",
                results.isEmpty() ? "N/A" : String.format("%.2f / 4.00", gpa)));
        summaryRow.add(makeSummaryBox("Average Marks",
                results.isEmpty() ? "N/A" : String.format("%.1f%%", avgMarks)));

        String[] cols = { "Course Code", "Course Name", "Semester", "Marks", "Grade", "Grade Point" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        for (int i = 0; i < results.size(); i++) {
            Result r = results.get(i);
            model.addRow(new Object[]{
                    r.getCourseCode(),
                    r.getCourseName(),
                    "Semester " + r.getSemester(),
                    String.format("%.1f", r.getMarks()),
                    r.getGrade(),
                    String.format("%.2f", r.getGradePoint())
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.add(summaryRow, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDirectoryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        JLabel heading = new JLabel("Student Directory (Public Information Only)");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(heading, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dirSearchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadDirectoryTable();
            }
        });
        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dirSearchField.setText("");
                loadDirectoryTable();
            }
        });
        dirSearchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadDirectoryTable();
            }
        });

        searchRow.add(new JLabel("Search (ID / Name / Dept):"));
        searchRow.add(dirSearchField);
        searchRow.add(searchBtn);
        searchRow.add(showAllBtn);
        topPanel.add(searchRow, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = { "Student ID", "Full Name", "Program Type", "Department", "Semester" };
        dirTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(dirTableModel);
        table.setRowHeight(28);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        loadDirectoryTable();
        return panel;
    }

    private void loadDirectoryTable() {
        List<Student> list = studentService.search(dirSearchField.getText());
        dirTableModel.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            dirTableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getFullName(),
                    s.getStudentType(),
                    s.getDepartment(),
                    "Semester " + s.getSemester()
            });
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame(dataStore, studentService, resultService).setVisible(true);
            dispose();
        }
    }

    private void addFieldRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel("  " + label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel val = new JLabel(value == null || value.isEmpty() ? "-" : value);
        val.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(lbl);
        panel.add(val);
    }

    private JPanel makeSummaryBox(String title, String value) {
        JPanel box = new JPanel(new BorderLayout(0, 5));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 12));
        titleLbl.setForeground(Color.GRAY);
        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Arial", Font.BOLD, 22));
        valLbl.setForeground(new Color(30, 60, 114));
        box.add(titleLbl, BorderLayout.NORTH);
        box.add(valLbl, BorderLayout.CENTER);
        return box;
    }
}
