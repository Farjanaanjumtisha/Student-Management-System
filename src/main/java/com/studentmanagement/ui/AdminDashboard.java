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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Administrator control panel.
 *
 * Uses JTabbedPane for simple navigation — no sidebar, no CardLayout.
 * Uses JOptionPane forms for Add/Edit dialogs — no separate dialog files.
 *
 * Three tabs:
 *   1. Dashboard  — live statistics
 *   2. Students   — CRUD + search
 *   3. Results    — CRUD + grade display
 */
public class AdminDashboard extends JFrame {

    private final DataStore      dataStore;
    private final StudentService studentService;
    private final ResultService  resultService;

    // Student tab components (kept as fields so they can be refreshed)
    private DefaultTableModel studentTableModel;
    private JTable            studentTable;
    private JTextField        studentSearchField;

    // Results tab components
    private DefaultTableModel resultTableModel;
    private JTable            resultTable;
    private JTextField        resultSearchField;
    private JLabel            gpaLabel;

    // Dashboard tab labels
    private JLabel totalStudentsLabel;
    private JLabel totalResultsLabel;
    private JLabel avgMarksLabel;
    private JLabel ugPgLabel;

    // Colors
    private static final Color NAVY    = new Color(25,  55, 109);
    private static final Color BLUE    = new Color(37,  99, 235);
    private static final Color GREEN   = new Color(22, 163,  74);
    private static final Color RED     = new Color(220,  38,  38);
    private static final Color BG      = new Color(245, 247, 250);
    private static final Color HEADER  = new Color(30,  41,  59);

    public AdminDashboard(DataStore dataStore, StudentService studentService, ResultService resultService) {
        this.dataStore      = dataStore;
        this.studentService = studentService;
        this.resultService  = resultService;
        buildUI();
        refreshAll();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Build the main window
    // ─────────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setTitle("Student Management System — Admin Console");
        setSize(1150, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel title = new JLabel("Student Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JButton logoutBtn = makeButton("Logout", RED);
        logoutBtn.addActionListener(e -> logout());
        JLabel adminTag = new JLabel("Administrator Console");
        adminTag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminTag.setForeground(new Color(148, 163, 184));
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(adminTag);
        rightHeader.add(logoutBtn);
        header.add(title, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabbed content
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(BG);
        tabs.addTab("  Dashboard  ",  buildDashboardTab());
        tabs.addTab("  Students  ",   buildStudentsTab());
        tabs.addTab("  Results  ",    buildResultsTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 1 — Dashboard
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 4 stat cards in a row
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);

        totalStudentsLabel = new JLabel("0");
        totalResultsLabel  = new JLabel("0");
        avgMarksLabel      = new JLabel("0.0%");
        ugPgLabel          = new JLabel("0 UG / 0 PG");

        cards.add(statCard("Total Students",     totalStudentsLabel, BLUE));
        cards.add(statCard("Total Results",      totalResultsLabel,  GREEN));
        cards.add(statCard("Average Marks",      avgMarksLabel,      new Color(217, 119, 6)));
        cards.add(statCard("Student Breakdown",  ugPgLabel,          NAVY));
        panel.add(cards, BorderLayout.NORTH);

        // Recent students table
        JPanel recentCard = card();
        recentCard.setLayout(new BorderLayout(0, 10));
        JLabel recentTitle = new JLabel("Recently Registered Students");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        recentTitle.setForeground(HEADER);
        recentCard.add(recentTitle, BorderLayout.NORTH);

        String[] cols = { "Student ID", "Name", "Type", "Department", "Semester" };
        DefaultTableModel recentModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable recentTable = makeTable(recentModel);
        recentCard.add(wrapTable(recentTable), BorderLayout.CENTER);

        // Fill recent table with last 5 students
        List<Student> all = studentService.getAll();
        for (int i = all.size() - 1; i >= Math.max(0, all.size() - 5); i--) {
            Student s = all.get(i);
            recentModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getStudentType(),
                    s.getDepartment(), "Semester " + s.getSemester()
            });
        }

        panel.add(recentCard, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 2 — Students
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top bar: title + Add button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Student Directory & Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(HEADER);
        JButton addBtn = makeButton("+ Add Student", BLUE);
        addBtn.addActionListener(e -> showAddStudentDialog());
        topBar.add(title, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Card with search + table + buttons
        JPanel contentCard = card();
        contentCard.setLayout(new BorderLayout(0, 12));

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        studentSearchField = new JTextField(22);
        JButton searchBtn = makeButton("Search", BLUE);
        JButton resetBtn  = makeButton("Show All", new Color(100, 116, 139));
        searchBtn.addActionListener(e -> refreshStudentTable());
        resetBtn.addActionListener(e -> { studentSearchField.setText(""); refreshStudentTable(); });
        studentSearchField.addActionListener(e -> refreshStudentTable());
        searchRow.add(new JLabel("Search (ID / Name / Dept):"));
        searchRow.add(studentSearchField);
        searchRow.add(searchBtn);
        searchRow.add(resetBtn);
        contentCard.add(searchRow, BorderLayout.NORTH);

        // Table
        String[] cols = { "Student ID", "Full Name", "Type", "Department", "Semester", "Email", "Phone" };
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = makeTable(studentTableModel);
        contentCard.add(wrapTable(studentTable), BorderLayout.CENTER);

        // Action buttons
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionRow.setOpaque(false);
        JButton editBtn    = makeButton("Edit Selected",    BLUE);
        JButton deleteBtn  = makeButton("Delete Selected",  RED);
        JButton viewBtn    = makeButton("View Profile",     new Color(100, 116, 139));
        editBtn.addActionListener(e   -> showEditStudentDialog());
        deleteBtn.addActionListener(e -> deleteSelectedStudent());
        viewBtn.addActionListener(e   -> viewStudentProfile());
        actionRow.add(viewBtn);
        actionRow.add(editBtn);
        actionRow.add(deleteBtn);
        contentCard.add(actionRow, BorderLayout.SOUTH);

        panel.add(contentCard, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 3 — Results
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Academic Results & Grades");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(HEADER);
        JButton addBtn = makeButton("+ Add Result", GREEN);
        addBtn.addActionListener(e -> showAddResultDialog());
        topBar.add(title, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Card
        JPanel contentCard = card();
        contentCard.setLayout(new BorderLayout(0, 12));

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        resultSearchField = new JTextField(16);
        gpaLabel = new JLabel("Search by Student ID to see GPA");
        gpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gpaLabel.setForeground(BLUE);
        JButton searchBtn = makeButton("Search", BLUE);
        JButton allBtn    = makeButton("Show All", new Color(100, 116, 139));
        searchBtn.addActionListener(e -> searchResults());
        allBtn.addActionListener(e -> { resultSearchField.setText(""); refreshResultTable(); });
        resultSearchField.addActionListener(e -> searchResults());
        searchRow.add(new JLabel("Student ID:"));
        searchRow.add(resultSearchField);
        searchRow.add(searchBtn);
        searchRow.add(allBtn);
        searchRow.add(Box.createHorizontalStrut(20));
        searchRow.add(gpaLabel);
        contentCard.add(searchRow, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Student ID", "Student Name", "Course Code", "Course Name",
                "Semester", "Marks", "Grade", "GPA Point" };
        resultTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resultTable = makeTable(resultTableModel);

        // Color grade column green/amber/red
        resultTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                            boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!sel) {
                    String g = v == null ? "" : v.toString();
                    if (g.startsWith("A") || g.startsWith("B")) c.setForeground(GREEN);
                    else if ("F".equals(g))                       c.setForeground(RED);
                    else                                           c.setForeground(new Color(217, 119, 6));
                }
                return c;
            }
        });
        contentCard.add(wrapTable(resultTable), BorderLayout.CENTER);

        // Action buttons
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionRow.setOpaque(false);
        JButton editBtn   = makeButton("Edit Marks",     BLUE);
        JButton deleteBtn = makeButton("Delete Result",  RED);
        editBtn.addActionListener(e   -> showEditResultDialog());
        deleteBtn.addActionListener(e -> deleteSelectedResult());
        actionRow.add(editBtn);
        actionRow.add(deleteBtn);
        contentCard.add(actionRow, BorderLayout.SOUTH);

        panel.add(contentCard, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Student CRUD actions
    // ─────────────────────────────────────────────────────────────────────────

    private void showAddStudentDialog() {
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{ "Undergraduate", "Postgraduate" });
        JTextField idField     = new JTextField();
        JTextField nameField   = new JTextField();
        JTextField emailField  = new JTextField();
        JTextField phoneField  = new JTextField();
        JTextField deptField   = new JTextField();
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{1,2,3,4,5,6,7,8,9,10,11,12});
        JTextField detailField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Program Type:"));   form.add(typeCombo);
        form.add(new JLabel("Student ID *:"));   form.add(idField);
        form.add(new JLabel("Full Name *:"));    form.add(nameField);
        form.add(new JLabel("Email *:"));        form.add(emailField);
        form.add(new JLabel("Phone:"));          form.add(phoneField);
        form.add(new JLabel("Department *:"));   form.add(deptField);
        form.add(new JLabel("Semester:"));       form.add(semCombo);
        form.add(new JLabel("Major / Research:")); form.add(detailField);

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Register New Student", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        // Validate required fields
        String id    = idField.getText().trim();
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String dept  = deptField.getText().trim();
        if (id.isEmpty() || name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID, Name, Email, and Department are required.");
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        try {
            String type   = (String) typeCombo.getSelectedItem();
            int    sem    = (Integer) semCombo.getSelectedItem();
            String phone  = phoneField.getText().trim();
            String detail = detailField.getText().trim();

            // Polymorphism in action — same variable holds different subclass objects
            Student student = "Postgraduate".equals(type)
                    ? new PostgraduateStudent(id, name, email, phone, dept, sem, detail)
                    : new UndergraduateStudent(id, name, email, phone, dept, sem, detail);

            studentService.add(student);
            dataStore.addUser(id, "student123", "STUDENT", id); // auto-create login

            refreshAll();
            JOptionPane.showMessageDialog(this,
                    "Student registered successfully!\nStudent login: " + id + " / student123");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditStudentDialog() {
        Student selected = getSelectedStudent();
        if (selected == null) return;

        JTextField nameField   = new JTextField(selected.getFullName());
        JTextField emailField  = new JTextField(selected.getEmail());
        JTextField phoneField  = new JTextField(selected.getPhone());
        JTextField deptField   = new JTextField(selected.getDepartment());
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{1,2,3,4,5,6,7,8,9,10,11,12});
        semCombo.setSelectedItem(selected.getSemester());
        JTextField detailField = new JTextField(selected.getProgramDetail());
        JTextField idField     = new JTextField(selected.getStudentId());
        idField.setEditable(false); // ID cannot be changed

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Student ID (fixed):"));  form.add(idField);
        form.add(new JLabel("Full Name *:"));         form.add(nameField);
        form.add(new JLabel("Email *:"));             form.add(emailField);
        form.add(new JLabel("Phone:"));               form.add(phoneField);
        form.add(new JLabel("Department *:"));        form.add(deptField);
        form.add(new JLabel("Semester:"));            form.add(semCombo);
        form.add(new JLabel("Major / Research:"));    form.add(detailField);

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Edit Student: " + selected.getStudentId(), JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String dept  = deptField.getText().trim();
        if (name.isEmpty() || email.isEmpty() || dept.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Email, and Department are required.");
            return;
        }

        try {
            selected.setFullName(name);
            selected.setEmail(email);
            selected.setPhone(phoneField.getText().trim());
            selected.setDepartment(dept);
            selected.setSemester((Integer) semCombo.getSelectedItem());
            selected.setProgramDetail(detailField.getText().trim());

            studentService.update(selected);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Student updated successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) return;

        int resultsCount = resultService.getByStudentId(selected.getStudentId()).size();
        String msg = "Delete student: " + selected.getFullName() + " (" + selected.getStudentId() + ")?"
                + (resultsCount > 0 ? "\n\nThis will also delete " + resultsCount + " related result record(s)." : "");

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            studentService.delete(selected.getStudentId());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Student deleted.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewStudentProfile() {
        Student s = getSelectedStudent();
        if (s == null) return;

        List<Result> results = resultService.getByStudentId(s.getStudentId());
        double gpa = resultService.calculateGpa(s.getStudentId());

        // Build a summary message using polymorphic methods
        StringBuilder sb = new StringBuilder();
        sb.append("┌─── Student Profile ──────────────────────────────────────\n");
        sb.append("│ ID          : ").append(s.getStudentId()).append("\n");
        sb.append("│ Name        : ").append(s.getFullName()).append("\n");
        sb.append("│ Type        : ").append(s.getStudentType()).append("\n");   // polymorphism
        sb.append("│ Academics   : ").append(s.getAcademicDetails()).append("\n"); // polymorphism
        sb.append("│ Email       : ").append(s.getEmail()).append("\n");
        sb.append("│ Phone       : ").append(s.getPhone()).append("\n");
        sb.append("│ Department  : ").append(s.getDepartment()).append("\n");
        sb.append("├─── Academic Results ─────────────────────────────────────\n");
        if (results.isEmpty()) {
            sb.append("│ No results recorded yet.\n");
        } else {
            sb.append(String.format("│ %-10s %-30s %-6s %-5s%n",
                    "Code", "Course", "Marks", "Grade"));
            for (Result r : results) {
                sb.append(String.format("│ %-10s %-30s %-6.1f %-5s%n",
                        r.getCourseCode(), r.getCourseName(), r.getMarks(), r.getGrade()));
            }
            sb.append("│\n");
            sb.append(String.format("│ Cumulative GPA: %.2f / 4.00%n", gpa));
        }
        sb.append("└─────────────────────────────────────────────────────────");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(new Color(248, 250, 252));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Profile: " + s.getFullName(), JOptionPane.PLAIN_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Result CRUD actions
    // ─────────────────────────────────────────────────────────────────────────

    private void showAddResultDialog() {
        List<Student> all = studentService.getAll();
        if (all.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one student first.");
            return;
        }

        // Build "ID - Name" combo options
        String[] options = new String[all.size()];
        for (int i = 0; i < all.size(); i++) {
            options[i] = all.get(i).getStudentId() + " - " + all.get(i).getFullName();
        }

        JComboBox<String> studentCombo = new JComboBox<>(options);
        JTextField codeField    = new JTextField();
        JTextField nameField    = new JTextField();
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{1,2,3,4,5,6,7,8,9,10,11,12});
        JTextField marksField   = new JTextField();
        JLabel gradePreview     = new JLabel("— enter marks to preview —");
        gradePreview.setForeground(new Color(100, 116, 139));

        // Live grade preview as user types marks
        marksField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updatePreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updatePreview(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            private void updatePreview() {
                try {
                    double m = Double.parseDouble(marksField.getText().trim());
                    if (GradeCalculator.isValid(m)) {
                        gradePreview.setText(GradeCalculator.getGradeInfo(m));
                        gradePreview.setForeground(GREEN);
                    } else {
                        gradePreview.setText("Marks must be 0–100");
                        gradePreview.setForeground(RED);
                    }
                } catch (NumberFormatException ex) {
                    gradePreview.setText("— enter marks to preview —");
                    gradePreview.setForeground(new Color(100, 116, 139));
                }
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Student *:"));      form.add(studentCombo);
        form.add(new JLabel("Course Code *:"));  form.add(codeField);
        form.add(new JLabel("Course Name *:"));  form.add(nameField);
        form.add(new JLabel("Semester:"));       form.add(semCombo);
        form.add(new JLabel("Marks (0–100) *:")); form.add(marksField);
        form.add(new JLabel("Grade (preview):")); form.add(gradePreview);

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Add Academic Result", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        String selected  = (String) studentCombo.getSelectedItem();
        String studentId = selected.split(" - ")[0];
        String code      = codeField.getText().trim().toUpperCase();
        String cname     = nameField.getText().trim();
        int    sem       = (Integer) semCombo.getSelectedItem();

        if (code.isEmpty() || cname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Code and Name are required.");
            return;
        }

        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (!GradeCalculator.isValid(marks)) {
                JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.");
                return;
            }
            resultService.add(studentId, code, cname, sem, marks);
            refreshAll();
            JOptionPane.showMessageDialog(this,
                    "Result saved. Grade: " + GradeCalculator.getGradeInfo(marks));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEditResultDialog() {
        Result r = getSelectedResult();
        if (r == null) return;

        JTextField codeField  = new JTextField(r.getCourseCode());
        JTextField nameField  = new JTextField(r.getCourseName());
        JComboBox<Integer> semCombo = new JComboBox<>(new Integer[]{1,2,3,4,5,6,7,8,9,10,11,12});
        semCombo.setSelectedItem(r.getSemester());
        JTextField marksField = new JTextField(String.valueOf(r.getMarks()));
        JLabel gradePreview   = new JLabel(GradeCalculator.getGradeInfo(r.getMarks()));
        gradePreview.setForeground(GREEN);

        marksField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updatePreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updatePreview(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview(); }
            private void updatePreview() {
                try {
                    double m = Double.parseDouble(marksField.getText().trim());
                    if (GradeCalculator.isValid(m)) {
                        gradePreview.setText(GradeCalculator.getGradeInfo(m));
                        gradePreview.setForeground(GREEN);
                    } else {
                        gradePreview.setText("Marks must be 0–100");
                        gradePreview.setForeground(RED);
                    }
                } catch (NumberFormatException ex) {
                    gradePreview.setText("—");
                }
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Student ID (fixed):")); form.add(new JLabel(r.getStudentId()));
        form.add(new JLabel("Course Code *:"));  form.add(codeField);
        form.add(new JLabel("Course Name *:"));  form.add(nameField);
        form.add(new JLabel("Semester:"));        form.add(semCombo);
        form.add(new JLabel("Marks (0–100) *:")); form.add(marksField);
        form.add(new JLabel("Grade (preview):")); form.add(gradePreview);

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Edit Result #" + r.getResultId(), JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        try {
            double marks = Double.parseDouble(marksField.getText().trim());
            if (!GradeCalculator.isValid(marks)) {
                JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.");
                return;
            }
            resultService.update(r.getResultId(), codeField.getText().trim(),
                    nameField.getText().trim(), (Integer) semCombo.getSelectedItem(), marks);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Result updated. New grade: " + GradeCalculator.getGradeInfo(marks));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedResult() {
        Result r = getSelectedResult();
        if (r == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete result for " + r.getStudentId() + " in " + r.getCourseCode() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            resultService.delete(r.getResultId());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Result deleted.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Search & refresh helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void refreshStudentTable() {
        String query = studentSearchField.getText().trim();
        List<Student> list = studentService.search(query);
        studentTableModel.setRowCount(0);
        for (Student s : list) {
            studentTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getStudentType(),
                    s.getDepartment(), "Semester " + s.getSemester(),
                    s.getEmail(), s.getPhone()
            });
        }
    }

    private void refreshResultTable() {
        List<Result> list = resultService.getAll();
        resultTableModel.setRowCount(0);
        for (Result r : list) {
            Student s = studentService.findById(r.getStudentId());
            String name = s != null ? s.getFullName() : "Unknown";
            resultTableModel.addRow(toResultRow(r, name));
        }
        gpaLabel.setText("Showing " + list.size() + " results");
    }

    private void searchResults() {
        String id = resultSearchField.getText().trim();
        if (id.isEmpty()) { refreshResultTable(); return; }

        List<Result> list = resultService.getByStudentId(id);
        resultTableModel.setRowCount(0);
        Student student = studentService.findById(id);
        String name = student != null ? student.getFullName() : "Unknown";
        for (Result r : list) {
            resultTableModel.addRow(toResultRow(r, name));
        }

        if (list.isEmpty()) {
            gpaLabel.setText("No results found for: " + id);
            gpaLabel.setForeground(RED);
        } else {
            double gpa = resultService.calculateGpa(id);
            gpaLabel.setText(name + " | " + list.size() + " courses | GPA: " + String.format("%.2f", gpa));
            gpaLabel.setForeground(BLUE);
        }
    }

    private Object[] toResultRow(Result r, String studentName) {
        return new Object[]{
                r.getResultId(), r.getStudentId(), studentName,
                r.getCourseCode(), r.getCourseName(), "Semester " + r.getSemester(),
                String.format("%.1f", r.getMarks()), r.getGrade(),
                String.format("%.2f", r.getGradePoint())
        };
    }

    private void refreshAll() {
        // Update dashboard stats
        int total = studentService.getTotalCount();
        int ug = 0, pg = 0;
        for (Student s : studentService.getAll()) {
            if ("Undergraduate".equals(s.getStudentType())) ug++; else pg++;
        }
        totalStudentsLabel.setText(String.valueOf(total));
        totalResultsLabel.setText(String.valueOf(resultService.getTotalCount()));
        avgMarksLabel.setText(String.format("%.1f%%", resultService.getOverallAvgMarks()));
        ugPgLabel.setText(ug + " UG  /  " + pg + " PG");

        // Refresh tables
        refreshStudentTable();
        refreshResultTable();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Return to login screen?",
                "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new LoginFrame(dataStore,
                    new com.studentmanagement.service.StudentService(dataStore),
                    new com.studentmanagement.service.ResultService(dataStore)).setVisible(true);
            dispose();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Selection helpers
    // ─────────────────────────────────────────────────────────────────────────

    private Student getSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student row first.");
            return null;
        }
        String id = studentTableModel.getValueAt(row, 0).toString();
        return studentService.findById(id);
    }

    private Result getSelectedResult() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a result row first.");
            return null;
        }
        int id = Integer.parseInt(resultTableModel.getValueAt(row, 0).toString());
        return resultService.findById(id);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Simple UI builder helpers (defined once, reused throughout)
    // ─────────────────────────────────────────────────────────────────────────

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setGridColor(new Color(226, 232, 240));
        return table;
    }

    private JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        return sp;
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        return p;
    }

    // Creates a simple statistics card for the dashboard
    private JPanel statCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(new Color(100, 116, 139));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(HEADER);
        p.add(titleLbl, BorderLayout.NORTH);
        p.add(valueLabel, BorderLayout.CENTER);
        return p;
    }
}
