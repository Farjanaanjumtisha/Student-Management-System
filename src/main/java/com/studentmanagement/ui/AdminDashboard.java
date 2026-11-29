package com.studentmanagement.ui;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.service.GradeCalculator;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Admin window with 3 tabs: Dashboard, Students, Results
public class AdminDashboard extends JFrame {

    private DataStore dataStore;
    private StudentService studentService;
    private ResultService resultService;

    // Dashboard components
    private JLabel totalStudentsLabel;
    private JLabel totalResultsLabel;
    private JLabel avgMarksLabel;
    private JLabel breakdownLabel;
    private DefaultTableModel recentTableModel;

    // Student tab components
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField studentSearchField;

    // Result tab components
    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JTextField resultSearchField;
    private JLabel gpaInfoLabel;

    public AdminDashboard(DataStore dataStore, StudentService studentService, ResultService resultService) {
        this.dataStore = dataStore;
        this.studentService = studentService;
        this.resultService = resultService;
        initUI();
        refreshAll();
    }

    private void initUI() {
        setTitle("Student Management System - Admin Panel");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 60, 114));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Student Management System - Administrator");
        title.setFont(new Font("Arial", Font.BOLD, 17));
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
        tabs.addTab("Dashboard", createDashboardTab());
        tabs.addTab("Manage Students", createStudentsTab());
        tabs.addTab("Manage Results", createResultsTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        totalStudentsLabel = new JLabel("0");
        totalResultsLabel = new JLabel("0");
        avgMarksLabel = new JLabel("0.0%");
        breakdownLabel = new JLabel("0 UG / 0 PG");

        statsRow.add(makeStatBox("Total Students", totalStudentsLabel));
        statsRow.add(makeStatBox("Total Results", totalResultsLabel));
        statsRow.add(makeStatBox("Average Marks", avgMarksLabel));
        statsRow.add(makeStatBox("UG / PG Count", breakdownLabel));
        panel.add(statsRow, BorderLayout.NORTH);

        JPanel recentPanel = new JPanel(new BorderLayout(0, 8));
        JLabel recentTitle = new JLabel("Recently Registered Students");
        recentTitle.setFont(new Font("Arial", Font.BOLD, 15));
        recentPanel.add(recentTitle, BorderLayout.NORTH);

        String[] cols = { "Student ID", "Full Name", "Type", "Department", "Semester" };
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentTableModel);
        recentTable.setRowHeight(28);
        recentPanel.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        panel.add(recentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Search and Add bar
        JPanel topBar = new JPanel(new BorderLayout());
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        studentSearchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchStudents();
            }
        });
        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                studentSearchField.setText("");
                refreshStudentTable();
            }
        });
        studentSearchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchStudents();
            }
        });

        searchRow.add(new JLabel("Search (ID / Name / Dept):"));
        searchRow.add(studentSearchField);
        searchRow.add(searchBtn);
        searchRow.add(showAllBtn);

        JButton addBtn = new JButton("+ Add Student");
        addBtn.setBackground(new Color(30, 100, 200));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addStudent();
            }
        });

        topBar.add(searchRow, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Student table
        String[] cols = { "Student ID", "Full Name", "Type", "Department", "Semester", "Email", "Phone" };
        studentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        studentTable = new JTable(studentTableModel);
        studentTable.setRowHeight(28);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Action buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton viewBtn = new JButton("View Profile");
        JButton editBtn = new JButton("Edit Selected");
        JButton deleteBtn = new JButton("Delete Selected");

        viewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewStudentProfile();
            }
        });
        editBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editStudent();
            }
        });
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteStudent();
            }
        });

        btnRow.add(viewBtn);
        btnRow.add(editBtn);
        btnRow.add(deleteBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Search and Add bar
        JPanel topBar = new JPanel(new BorderLayout());
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        resultSearchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        gpaInfoLabel = new JLabel(" ");
        gpaInfoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gpaInfoLabel.setForeground(new Color(30, 100, 200));

        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchResults();
            }
        });
        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resultSearchField.setText("");
                refreshResultTable();
            }
        });
        resultSearchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchResults();
            }
        });

        searchRow.add(new JLabel("Search by Student ID:"));
        searchRow.add(resultSearchField);
        searchRow.add(searchBtn);
        searchRow.add(showAllBtn);
        searchRow.add(gpaInfoLabel);

        JButton addBtn = new JButton("+ Add Result");
        addBtn.setBackground(new Color(34, 139, 34));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addResult();
            }
        });

        topBar.add(searchRow, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Result table
        String[] cols = { "ID", "Student ID", "Student Name", "Course Code", "Course Name",
                "Semester", "Marks", "Grade", "Grade Point" };
        resultTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        resultTable = new JTable(resultTableModel);
        resultTable.setRowHeight(28);
        panel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        // Action buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton editBtn = new JButton("Edit Marks");
        JButton deleteBtn = new JButton("Delete Result");

        editBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editResult();
            }
        });
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteResult();
            }
        });

        btnRow.add(editBtn);
        btnRow.add(deleteBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        return panel;
    }

    private void addStudent() {
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{ "Undergraduate", "Postgraduate" });
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField deptField = new JTextField();
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{ 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 });
        JTextField detailField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Program Type:"));
        form.add(typeCombo);
        form.add(new JLabel("Student ID *:"));
        form.add(idField);
        form.add(new JLabel("Full Name *:"));
        form.add(nameField);
        form.add(new JLabel("Email *:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Department *:"));
        form.add(deptField);
        form.add(new JLabel("Semester:"));
        form.add(semCombo);
        form.add(new JLabel("Major / Research:"));
        form.add(detailField);

        int option = JOptionPane.showConfirmDialog(this, form, "Register New Student", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String dept = deptField.getText().trim();
        int sem = (Integer) semCombo.getSelectedItem();
        String detail = detailField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();

        if (id.isEmpty() || name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID, Name, Email, and Department are required.");
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        try {
            Student student;
            if (type.equals("Postgraduate")) {
                student = new PostgraduateStudent(id, name, email, phone, dept, sem, detail);
            } else {
                student = new UndergraduateStudent(id, name, email, phone, dept, sem, detail);
            }
            studentService.add(student);
            dataStore.addUser(id, "student123", "STUDENT", id);
            refreshAll();
            JOptionPane.showMessageDialog(this,
                    "Student registered successfully!\nDefault login: " + id + " / student123");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }

        JTextField idField = new JTextField(selected.getStudentId());
        idField.setEditable(false);
        JTextField nameField = new JTextField(selected.getFullName());
        JTextField emailField = new JTextField(selected.getEmail());
        JTextField phoneField = new JTextField(selected.getPhone());
        JTextField deptField = new JTextField(selected.getDepartment());
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{ 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 });
        semCombo.setSelectedItem(selected.getSemester());
        JTextField detailField = new JTextField(selected.getProgramDetail());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Full Name *:"));
        form.add(nameField);
        form.add(new JLabel("Email *:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Department *:"));
        form.add(deptField);
        form.add(new JLabel("Semester:"));
        form.add(semCombo);
        form.add(new JLabel("Major / Research:"));
        form.add(detailField);

        int option = JOptionPane.showConfirmDialog(this, form, "Edit Student", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String dept = deptField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Email, and Department are required.");
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        selected.setFullName(name);
        selected.setEmail(email);
        selected.setPhone(phoneField.getText().trim());
        selected.setDepartment(dept);
        selected.setSemester((Integer) semCombo.getSelectedItem());
        selected.setProgramDetail(detailField.getText().trim());

        studentService.update(selected);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Student updated successfully.");
    }

    private void deleteStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }

        int resultCount = resultService.getByStudentId(selected.getStudentId()).size();
        String message = "Delete student " + selected.getFullName() + " (" + selected.getStudentId() + ")?";
        if (resultCount > 0) {
            message += "\nThis will also delete " + resultCount + " related result(s).";
        }

        int confirm = JOptionPane.showConfirmDialog(this, message, "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        studentService.delete(selected.getStudentId());
        refreshAll();
        JOptionPane.showMessageDialog(this, "Student deleted successfully.");
    }

    private void viewStudentProfile() {
        Student s = getSelectedStudent();
        if (s == null) {
            return;
        }

        List<Result> results = resultService.getByStudentId(s.getStudentId());
        double gpa = resultService.calculateGpa(s.getStudentId());

        String text = "Student ID   : " + s.getStudentId() + "\n"
                + "Full Name    : " + s.getFullName() + "\n"
                + "Program Type : " + s.getStudentType() + "\n"
                + "Academics    : " + s.getAcademicDetails() + "\n"
                + "Department   : " + s.getDepartment() + "\n"
                + "Email        : " + s.getEmail() + "\n"
                + "Phone        : " + s.getPhone() + "\n\n"
                + "Academic Results:\n";

        if (results.isEmpty()) {
            text += "No results recorded yet.";
        } else {
            for (int i = 0; i < results.size(); i++) {
                Result r = results.get(i);
                text += String.format("  %s - %s : %.1f (%s, GP %.2f)%n",
                        r.getCourseCode(), r.getCourseName(), r.getMarks(), r.getGrade(), r.getGradePoint());
            }
            text += String.format("%nCumulative GPA: %.2f / 4.00", gpa);
        }

        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Student Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addResult() {
        List<Student> students = studentService.getAll();
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a student first.");
            return;
        }

        String[] studentOptions = new String[students.size()];
        for (int i = 0; i < students.size(); i++) {
            studentOptions[i] = students.get(i).toString();
        }

        JComboBox<String> studentCombo = new JComboBox<>(studentOptions);
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{ 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 });
        JTextField marksField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Student *:"));
        form.add(studentCombo);
        form.add(new JLabel("Course Code *:"));
        form.add(codeField);
        form.add(new JLabel("Course Name *:"));
        form.add(nameField);
        form.add(new JLabel("Semester:"));
        form.add(semCombo);
        form.add(new JLabel("Marks (0 - 100) *:"));
        form.add(marksField);

        int option = JOptionPane.showConfirmDialog(this, form, "Add Result", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String selected = (String) studentCombo.getSelectedItem();
        String studentId = selected.split(" - ")[0];
        String code = codeField.getText().trim().toUpperCase();
        String courseName = nameField.getText().trim();
        int sem = (Integer) semCombo.getSelectedItem();

        if (code.isEmpty() || courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Code and Course Name are required.");
            return;
        }

        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (!GradeCalculator.isValid(marks)) {
                JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.");
                return;
            }
            resultService.add(studentId, code, courseName, sem, marks);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Result saved! Grade: " + GradeCalculator.getGradeInfo(marks));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks.");
        }
    }

    private void editResult() {
        Result r = getSelectedResult();
        if (r == null) {
            return;
        }

        JTextField codeField = new JTextField(r.getCourseCode());
        JTextField nameField = new JTextField(r.getCourseName());
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{ 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 });
        semCombo.setSelectedItem(r.getSemester());
        JTextField marksField = new JTextField(String.valueOf(r.getMarks()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(new JLabel(r.getStudentId()));
        form.add(new JLabel("Course Code *:"));
        form.add(codeField);
        form.add(new JLabel("Course Name *:"));
        form.add(nameField);
        form.add(new JLabel("Semester:"));
        form.add(semCombo);
        form.add(new JLabel("Marks (0 - 100) *:"));
        form.add(marksField);

        int option = JOptionPane.showConfirmDialog(this, form, "Edit Result", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String code = codeField.getText().trim();
        String courseName = nameField.getText().trim();
        if (code.isEmpty() || courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Code and Course Name are required.");
            return;
        }

        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (!GradeCalculator.isValid(marks)) {
                JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.");
                return;
            }
            resultService.update(r.getResultId(), code, courseName, (Integer) semCombo.getSelectedItem(), marks);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Result updated! New grade: " + GradeCalculator.getGradeInfo(marks));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks.");
        }
    }

    private void deleteResult() {
        Result r = getSelectedResult();
        if (r == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete result for " + r.getStudentId() + " (" + r.getCourseCode() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        resultService.delete(r.getResultId());
        refreshAll();
        JOptionPane.showMessageDialog(this, "Result deleted.");
    }

    private void searchStudents() {
        String query = studentSearchField.getText().trim();
        List<Student> list = studentService.search(query);
        fillStudentTable(list);
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students found matching: " + query);
        }
    }

    private void refreshStudentTable() {
        fillStudentTable(studentService.search(studentSearchField.getText()));
    }

    private void fillStudentTable(List<Student> list) {
        studentTableModel.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            studentTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getStudentType(),
                    s.getDepartment(), "Semester " + s.getSemester(),
                    s.getEmail(), s.getPhone()
            });
        }
    }

    private void searchResults() {
        String id = resultSearchField.getText().trim();
        if (id.isEmpty()) {
            refreshResultTable();
            return;
        }
        List<Result> list = resultService.getByStudentId(id);
        fillResultTable(list);

        if (list.isEmpty()) {
            gpaInfoLabel.setText("No results found for: " + id);
            JOptionPane.showMessageDialog(this, "No results found for Student ID: " + id);
        } else {
            double gpa = resultService.calculateGpa(id);
            gpaInfoLabel.setText(id + " | GPA: " + String.format("%.2f", gpa));
        }
    }

    private void refreshResultTable() {
        List<Result> list = resultService.getAll();
        fillResultTable(list);
        gpaInfoLabel.setText("Total Results: " + list.size());
    }

    private void fillResultTable(List<Result> list) {
        resultTableModel.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Result r = list.get(i);
            Student s = studentService.findById(r.getStudentId());
            String studentName = (s != null) ? s.getFullName() : "Unknown";
            resultTableModel.addRow(new Object[]{
                    r.getResultId(), r.getStudentId(), studentName,
                    r.getCourseCode(), r.getCourseName(), "Semester " + r.getSemester(),
                    String.format("%.1f", r.getMarks()), r.getGrade(),
                    String.format("%.2f", r.getGradePoint())
            });
        }
    }

    private void refreshAll() {
        List<Student> allStudents = studentService.getAll();
        int ug = 0;
        int pg = 0;
        for (int i = 0; i < allStudents.size(); i++) {
            if (allStudents.get(i).getStudentType().equals("Undergraduate")) {
                ug++;
            } else {
                pg++;
            }
        }

        totalStudentsLabel.setText(String.valueOf(studentService.getTotalCount()));
        totalResultsLabel.setText(String.valueOf(resultService.getTotalCount()));
        avgMarksLabel.setText(String.format("%.1f%%", resultService.getOverallAvgMarks()));
        breakdownLabel.setText(ug + " UG / " + pg + " PG");

        recentTableModel.setRowCount(0);
        int start = Math.max(0, allStudents.size() - 5);
        for (int i = allStudents.size() - 1; i >= start; i--) {
            Student s = allStudents.get(i);
            recentTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getStudentType(),
                    s.getDepartment(), "Semester " + s.getSemester()
            });
        }

        refreshStudentTable();
        refreshResultTable();
    }

    private Student getSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.");
            return null;
        }
        String id = studentTableModel.getValueAt(row, 0).toString();
        return studentService.findById(id);
    }

    private Result getSelectedResult() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a result from the table first.");
            return null;
        }
        int id = Integer.parseInt(resultTableModel.getValueAt(row, 0).toString());
        return resultService.findById(id);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame(dataStore, studentService, resultService).setVisible(true);
            dispose();
        }
    }

    private JPanel makeStatBox(String title, JLabel valueLabel) {
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 12));
        titleLbl.setForeground(Color.GRAY);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
        valueLabel.setForeground(new Color(30, 60, 114));
        box.add(titleLbl, BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        return box;
    }
}
