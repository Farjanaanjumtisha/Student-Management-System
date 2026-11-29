package com.studentmanagement.ui.panels;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.dialogs.AddResultDialog;
import com.studentmanagement.ui.dialogs.AddStudentDialog;
import com.studentmanagement.ui.dialogs.StudentDetailsDialog;
import com.studentmanagement.util.UIHelper;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Admin overview dashboard displaying live KPI statistics, quick actions,
 * and recently registered students from actual stored data.
 */
public class DashboardPanel extends JPanel {

    private final StudentService studentService;
    private final ResultService resultService;
    private final Consumer<String> navigateCallback;
    private final Runnable refreshAllCallback;

    private JLabel totalStudentsValue;
    private JLabel totalStudentsSub;
    private JLabel totalResultsValue;
    private JLabel totalResultsSub;
    private JLabel avgMarksValue;
    private JLabel avgMarksSub;
    private JLabel deptCountValue;
    private JLabel deptCountSub;
    private DefaultTableModel recentTableModel;
    private JTable recentTable;

    public DashboardPanel(StudentService studentService, ResultService resultService,
                          Consumer<String> navigateCallback, Runnable refreshAllCallback) {
        this.studentService = studentService;
        this.resultService = resultService;
        this.navigateCallback = navigateCallback;
        this.refreshAllCallback = refreshAllCallback;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIHelper.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);

        totalStudentsValue = new JLabel("0");
        totalStudentsSub = new JLabel("Loading...");
        totalResultsValue = new JLabel("0");
        totalResultsSub = new JLabel("Loading...");
        avgMarksValue = new JLabel("0.0%");
        avgMarksSub = new JLabel("Across all courses");
        deptCountValue = new JLabel("0");
        deptCountSub = new JLabel("Academic departments");

        kpiGrid.add(UIHelper.createStatCard(
                "Total Students", totalStudentsValue, totalStudentsSub,
                UIHelper.PRIMARY_BLUE, UIHelper.IconType.STUDENTS));
        kpiGrid.add(UIHelper.createStatCard(
                "Academic Results", totalResultsValue, totalResultsSub,
                UIHelper.SUCCESS_GREEN, UIHelper.IconType.RESULTS));
        kpiGrid.add(UIHelper.createStatCard(
                "Average Marks", avgMarksValue, avgMarksSub,
                UIHelper.WARNING_AMBER, UIHelper.IconType.DASHBOARD));
        kpiGrid.add(UIHelper.createStatCard(
                "Active Departments", deptCountValue, deptCountSub,
                UIHelper.NAVY_SURFACE, UIHelper.IconType.PROFILE));

        add(kpiGrid, BorderLayout.NORTH);

        // Center area: Quick Actions + Recent Students
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);

        JPanel quickActionsCard = UIHelper.createCardPanel(16);
        quickActionsCard.setLayout(new BorderLayout(0, 10));
        JLabel qaTitle = new JLabel("Quick Management Actions");
        qaTitle.setFont(UIHelper.FONT_SECTION_TITLE);
        qaTitle.setForeground(UIHelper.TEXT_DARK);
        quickActionsCard.add(qaTitle, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        btnRow.setOpaque(false);

        JButton addStudentBtn = UIHelper.createPrimaryButton("Register New Student", UIHelper.IconType.ADD);
        JButton addResultBtn = UIHelper.createSuccessButton("Add Academic Result", UIHelper.IconType.RESULTS);
        JButton manageStudentsBtn = UIHelper.createSecondaryButton("Manage Students", UIHelper.IconType.STUDENTS);
        JButton searchBtn = UIHelper.createSecondaryButton("Search Records", UIHelper.IconType.SEARCH);

        addStudentBtn.addActionListener(e -> {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new AddStudentDialog(owner, studentService, refreshAllCallback).setVisible(true);
        });
        addResultBtn.addActionListener(e -> {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new AddResultDialog(owner, studentService, resultService, refreshAllCallback).setVisible(true);
        });
        manageStudentsBtn.addActionListener(e -> navigateCallback.accept("STUDENTS"));
        searchBtn.addActionListener(e -> navigateCallback.accept("SEARCH"));

        btnRow.add(addStudentBtn);
        btnRow.add(addResultBtn);
        btnRow.add(manageStudentsBtn);
        btnRow.add(searchBtn);
        quickActionsCard.add(btnRow, BorderLayout.CENTER);
        centerPanel.add(quickActionsCard, BorderLayout.NORTH);

        // Recently Registered Students Card
        JPanel recentCard = UIHelper.createCardPanel(16);
        recentCard.setLayout(new BorderLayout(0, 10));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recently Registered Students");
        recentTitle.setFont(UIHelper.FONT_SECTION_TITLE);
        recentTitle.setForeground(UIHelper.TEXT_DARK);

        JButton viewSelectedBtn = UIHelper.createSecondaryButton("View Selected Profile", UIHelper.IconType.VIEW);
        viewSelectedBtn.addActionListener(e -> openSelectedStudentProfile());

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewSelectedBtn, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Full Name", "Program Type", "Department", "Semester", "Email"};
        recentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new JTable(recentTableModel);
        UIHelper.styleTable(recentTable);
        recentCard.add(UIHelper.wrapTable(recentTable), BorderLayout.CENTER);

        centerPanel.add(recentCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void openSelectedStudentProfile() {
        int row = recentTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showError(this, "Please select a student row to view details.");
            return;
        }
        String studentId = recentTableModel.getValueAt(row, 0).toString();
        Student student = studentService.getStudentById(studentId);
        if (student != null) {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new StudentDetailsDialog(owner, student, resultService).setVisible(true);
        }
    }

    public final void refreshData() {
        List<Student> allStudents = studentService.getAllStudents();
        int totalStudents = allStudents.size();
        int ugCount = studentService.countByType(UndergraduateStudent.TYPE_NAME);
        int pgCount = studentService.countByType(PostgraduateStudent.TYPE_NAME);

        totalStudentsValue.setText(String.valueOf(totalStudents));
        totalStudentsSub.setText(ugCount + " Undergraduate  |  " + pgCount + " Postgraduate");

        int totalResults = resultService.getTotalResultCount();
        totalResultsValue.setText(String.valueOf(totalResults));
        totalResultsSub.setText(totalResults == 0
                ? "No results recorded yet"
                : "Course evaluations stored");

        double avgMarks = resultService.calculateOverallAverageMarks();
        avgMarksValue.setText(String.format("%.1f%%", avgMarks));
        avgMarksSub.setText("Mean score across " + totalResults + " records");

        Set<String> activeDepts = new HashSet<>();
        for (Student s : allStudents) {
            activeDepts.add(s.getDepartment());
        }
        deptCountValue.setText(String.valueOf(activeDepts.size()));
        deptCountSub.setText("With enrolled students");

        recentTableModel.setRowCount(0);
        for (Student s : studentService.getRecentStudents(6)) {
            recentTableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getFullName(),
                    s.getStudentType(),
                    s.getDepartment(),
                    "Semester " + s.getSemester(),
                    s.getEmail()
            });
        }
    }
}
