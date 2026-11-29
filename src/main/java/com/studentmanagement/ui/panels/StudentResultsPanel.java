package com.studentmanagement.ui.panels;

import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.util.UIHelper;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Read-only academic results and GPA summary panel for a logged-in student.
 */
public class StudentResultsPanel extends JPanel {

    private final Student student;
    private final ResultService resultService;

    private JLabel coursesValue;
    private JLabel gpaValue;
    private JLabel avgMarksValue;
    private JComboBox<String> semesterFilter;
    private DefaultTableModel tableModel;

    public StudentResultsPanel(Student student, ResultService resultService) {
        this.student = student;
        this.resultService = resultService;
        buildUI();
        loadResults();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIHelper.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);

        coursesValue = new JLabel("0");
        gpaValue = new JLabel("0.00");
        avgMarksValue = new JLabel("0.0%");

        kpiRow.add(UIHelper.createStatCard(
                "Courses Evaluated", coursesValue, new JLabel("Recorded examination results"),
                UIHelper.PRIMARY_BLUE, UIHelper.IconType.RESULTS));
        kpiRow.add(UIHelper.createStatCard(
                "Cumulative GPA", gpaValue, new JLabel("On a 4.00 grading scale"),
                UIHelper.SUCCESS_GREEN, UIHelper.IconType.DASHBOARD));
        kpiRow.add(UIHelper.createStatCard(
                "Average Marks", avgMarksValue, new JLabel("Across all completed courses"),
                UIHelper.WARNING_AMBER, UIHelper.IconType.PROFILE));
        add(kpiRow, BorderLayout.NORTH);

        JPanel card = UIHelper.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 12));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel title = new JLabel("Course-Wise Examination Results");
        title.setFont(UIHelper.FONT_SECTION_TITLE);
        title.setForeground(UIHelper.TEXT_DARK);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        semesterFilter = UIHelper.createComboBox(new String[]{"All Semesters"});
        semesterFilter.addActionListener(e -> populateTable());
        filterPanel.add(UIHelper.createFormLabel("Filter:"));
        filterPanel.add(semesterFilter);

        headerRow.add(title, BorderLayout.WEST);
        headerRow.add(filterPanel, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        String[] cols = {"Course Code", "Course Name", "Semester", "Obtained Marks", "Letter Grade", "Grade Point"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(UIHelper.createGradeCellRenderer());
        card.add(UIHelper.wrapTable(table), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private void loadResults() {
        List<Result> results = resultService.getResultsByStudentId(student.getStudentId());
        coursesValue.setText(String.valueOf(results.size()));

        if (results.isEmpty()) {
            gpaValue.setText("N/A");
            avgMarksValue.setText("N/A");
        } else {
            double gpa = resultService.calculateGpa(student.getStudentId());
            double totalMarks = 0.0;
            for (Result r : results) {
                totalMarks += r.getMarks();
            }
            gpaValue.setText(String.format("%.2f", gpa));
            avgMarksValue.setText(String.format("%.1f%%", totalMarks / results.size()));
        }

        Set<Integer> semesters = new TreeSet<>();
        for (Result r : results) {
            semesters.add(r.getSemester());
        }
        semesterFilter.removeAllItems();
        semesterFilter.addItem("All Semesters");
        for (Integer sem : semesters) {
            semesterFilter.addItem("Semester " + sem);
        }

        populateTable();
    }

    private void populateTable() {
        tableModel.setRowCount(0);
        List<Result> results = resultService.getResultsByStudentId(student.getStudentId());
        String selectedFilter = (String) semesterFilter.getSelectedItem();

        for (Result r : results) {
            if (selectedFilter != null && !"All Semesters".equals(selectedFilter)) {
                String expected = "Semester " + r.getSemester();
                if (!expected.equals(selectedFilter)) {
                    continue;
                }
            }
            tableModel.addRow(new Object[]{
                    r.getCourseCode(),
                    r.getCourseName(),
                    "Semester " + r.getSemester(),
                    String.format("%.1f", r.getMarks()),
                    r.getGrade(),
                    String.format("%.2f", r.getGradePoint())
            });
        }
    }
}
