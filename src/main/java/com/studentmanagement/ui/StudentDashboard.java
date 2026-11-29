package com.studentmanagement.ui;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Student portal — read-only view of personal and academic information.
 * No admin controls are present here.
 *
 * Three tabs:
 *   1. My Profile  — personal + academic details (uses polymorphic methods!)
 *   2. My Results  — course-wise grades and GPA
 *   3. Directory   — search other students (private details hidden)
 */
public class StudentDashboard extends JFrame {

    private final Student        student;
    private final DataStore      dataStore;
    private final StudentService studentService;
    private final ResultService  resultService;

    private static final Color NAVY   = new Color(25,  55, 109);
    private static final Color BLUE   = new Color(37,  99, 235);
    private static final Color GREEN  = new Color(22, 163,  74);
    private static final Color RED    = new Color(220,  38,  38);
    private static final Color BG     = new Color(245, 247, 250);
    private static final Color HEADER = new Color(30,  41,  59);

    public StudentDashboard(Student student, DataStore dataStore,
                            StudentService studentService, ResultService resultService) {
        this.student        = student;
        this.dataStore      = dataStore;
        this.studentService = studentService;
        this.resultService  = resultService;
        buildUI();
    }

    private void buildUI() {
        setTitle("Student Management System — Student Portal");
        setSize(1050, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        JLabel nameLabel = new JLabel("Welcome, " + student.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nameLabel.setForeground(Color.WHITE);
        JButton logoutBtn = makeButton("Logout", RED);
        logoutBtn.addActionListener(e -> logout());
        JLabel info = new JLabel(student.getStudentId() + "  |  " + student.getStudentType());
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(new Color(148, 163, 184));
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(info);
        rightHeader.add(logoutBtn);
        header.add(nameLabel, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  My Profile  ",   buildProfileTab());
        tabs.addTab("  My Results  ",   buildResultsTab());
        tabs.addTab("  Directory  ",    buildDirectoryTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 1 — Profile (uses polymorphic getStudentType / getAcademicDetails)
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildProfileTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("My Profile & Academic Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(HEADER);
        panel.add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 18, 0));
        cards.setOpaque(false);

        // Personal info card
        JPanel personalCard = infoCard("Personal Information");
        addInfoRow(personalCard, "Student ID",     student.getStudentId());
        addInfoRow(personalCard, "Full Name",      student.getFullName());
        addInfoRow(personalCard, "Email",          student.getEmail());
        addInfoRow(personalCard, "Phone",          student.getPhone());
        cards.add(personalCard);

        // Academic info card — calls polymorphic methods on the Student reference
        double gpa = resultService.calculateGpa(student.getStudentId());
        int    courseCount = resultService.getByStudentId(student.getStudentId()).size();

        JPanel acadCard = infoCard("Academic Information");
        addInfoRow(acadCard, "Program Type",    student.getStudentType());     // polymorphism!
        addInfoRow(acadCard, "Department",      student.getDepartment());
        addInfoRow(acadCard, "Semester",        "Semester " + student.getSemester());
        addInfoRow(acadCard, "Academic Details", student.getAcademicDetails()); // polymorphism!
        addInfoRow(acadCard, "Courses Done",    String.valueOf(courseCount));
        addInfoRow(acadCard, "Cumulative GPA",  courseCount == 0 ? "No results yet"
                : String.format("%.2f / 4.00", gpa));
        cards.add(acadCard);

        panel.add(cards, BorderLayout.CENTER);

        JLabel note = new JLabel("Contact Administration to update your personal details.");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        note.setForeground(new Color(100, 116, 139));
        note.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 2 — My Results & GPA
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("My Examination Results");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(HEADER);
        panel.add(title, BorderLayout.NORTH);

        List<Result> results = resultService.getByStudentId(student.getStudentId());
        double gpa = resultService.calculateGpa(student.getStudentId());
        double avgMarks = results.isEmpty() ? 0 :
                results.stream().mapToDouble(Result::getMarks).average().orElse(0);

        // Three stat cards
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.add(statCard("Courses Recorded",  String.valueOf(results.size()), BLUE));
        statsRow.add(statCard("Cumulative GPA",    results.isEmpty() ? "N/A" : String.format("%.2f / 4.00", gpa), GREEN));
        statsRow.add(statCard("Average Marks",     results.isEmpty() ? "N/A" : String.format("%.1f%%", avgMarks), NAVY));
        panel.add(statsRow, BorderLayout.CENTER);  // temp position

        // Results table
        String[] cols = { "Course Code", "Course Name", "Semester", "Marks", "Grade", "Grade Point" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Result r : results) {
            model.addRow(new Object[]{
                    r.getCourseCode(), r.getCourseName(), "Semester " + r.getSemester(),
                    String.format("%.1f", r.getMarks()), r.getGrade(),
                    String.format("%.2f", r.getGradePoint())
            });
        }
        JTable table = makeTable(model);
        // Color the grade column
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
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

        // Build the full tab content
        JPanel contentArea = new JPanel(new BorderLayout(0, 14));
        contentArea.setOpaque(false);
        contentArea.add(statsRow, BorderLayout.NORTH);
        contentArea.add(wrapTable(table), BorderLayout.CENTER);

        panel.remove(statsRow); // remove from earlier placeholder
        panel.add(contentArea, BorderLayout.CENTER);

        if (results.isEmpty()) {
            JLabel empty = new JLabel("No results recorded yet. Contact administration.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            empty.setForeground(new Color(100, 116, 139));
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(empty, BorderLayout.SOUTH);
        }
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TAB 3 — Student Directory (private info is hidden)
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildDirectoryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Student Directory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(HEADER);
        JLabel note = new JLabel("Private contact details (email, phone) are not shown.");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        note.setForeground(new Color(100, 116, 139));
        topBar.add(title, BorderLayout.NORTH);
        topBar.add(note, BorderLayout.SOUTH);
        panel.add(topBar, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        JTextField searchField = new JTextField(22);
        JButton searchBtn = makeButton("Search", BLUE);
        JButton allBtn    = makeButton("Show All", new Color(100, 116, 139));

        // Table (no email or phone columns)
        String[] cols = { "Student ID", "Full Name", "Program Type", "Department", "Semester" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = makeTable(model);

        // Helper to fill the table from a list
        Runnable fillTable = () -> {
            String query = searchField.getText().trim();
            List<Student> list = studentService.search(query);
            model.setRowCount(0);
            for (Student s : list) {
                model.addRow(new Object[]{
                        s.getStudentId(), s.getFullName(), s.getStudentType(),
                        s.getDepartment(), "Semester " + s.getSemester()
                });
            }
        };

        searchBtn.addActionListener(e -> fillTable.run());
        allBtn.addActionListener(e -> { searchField.setText(""); fillTable.run(); });
        searchField.addActionListener(e -> fillTable.run());
        fillTable.run(); // fill on first open

        searchRow.add(new JLabel("Search (ID or Name):"));
        searchRow.add(searchField);
        searchRow.add(searchBtn);
        searchRow.add(allBtn);
        card.add(searchRow, BorderLayout.NORTH);
        card.add(wrapTable(table), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Logout
    // ─────────────────────────────────────────────────────────────────────────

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
    //  Simple UI helpers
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

    private JPanel infoCard(String title) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(BLUE);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(12));
        return card;
    }

    private void addInfoRow(JPanel card, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 116, 139));
        lbl.setPreferredSize(new Dimension(130, 24));
        JLabel val = new JLabel(value == null || value.isBlank() ? "—" : value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        val.setForeground(HEADER);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        card.add(row);
        card.add(Box.createVerticalStrut(6));
    }

    private JPanel statCard(String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(new Color(100, 116, 139));
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLbl.setForeground(HEADER);
        p.add(titleLbl, BorderLayout.NORTH);
        p.add(valueLbl, BorderLayout.CENTER);
        return p;
    }
}
