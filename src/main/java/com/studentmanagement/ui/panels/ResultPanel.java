package com.studentmanagement.ui.panels;

import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.dialogs.AddResultDialog;
import com.studentmanagement.ui.dialogs.EditResultDialog;
import com.studentmanagement.util.UIHelper;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;

/**
 * Admin panel for adding, viewing, searching, updating, and deleting academic results.
 */
public class ResultPanel extends JPanel {

    private final StudentService studentService;
    private final ResultService resultService;
    private final Runnable refreshAllCallback;

    private JTextField studentIdSearchField;
    private JLabel summaryBannerLabel;
    private DefaultTableModel tableModel;
    private JTable resultTable;

    public ResultPanel(StudentService studentService, ResultService resultService,
                       Runnable refreshAllCallback) {
        this.studentService = studentService;
        this.resultService = resultService;
        this.refreshAllCallback = refreshAllCallback;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UIHelper.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel(new BorderLayout());
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Academic Results & Grading");
        title.setFont(UIHelper.FONT_PAGE_TITLE);
        title.setForeground(UIHelper.TEXT_DARK);
        summaryBannerLabel = new JLabel("All stored results");
        summaryBannerLabel.setFont(UIHelper.FONT_SUBTITLE);
        summaryBannerLabel.setForeground(UIHelper.TEXT_MUTED);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(summaryBannerLabel, BorderLayout.SOUTH);

        JButton addBtn = UIHelper.createPrimaryButton("Add Result", UIHelper.IconType.ADD);
        addBtn.addActionListener(e -> {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            String prefill = studentIdSearchField.getText().trim();
            new AddResultDialog(owner, studentService, resultService,
                    prefill.isEmpty() ? null : prefill, refreshAllCallback).setVisible(true);
        });

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Card
        JPanel card = UIHelper.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 12));

        // Search Row
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchBar.setOpaque(false);
        studentIdSearchField = UIHelper.createTextField();
        studentIdSearchField.setColumns(18);
        studentIdSearchField.addActionListener(e -> searchByStudentId());

        JButton searchBtn = UIHelper.createPrimaryButton("Search by Student ID", UIHelper.IconType.SEARCH);
        JButton showAllBtn = UIHelper.createSecondaryButton("Show All Results");

        searchBtn.addActionListener(e -> searchByStudentId());
        showAllBtn.addActionListener(e -> {
            studentIdSearchField.setText("");
            refreshData();
        });

        searchBar.add(UIHelper.createFormLabel("Student ID:"));
        searchBar.add(studentIdSearchField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        card.add(searchBar, BorderLayout.NORTH);

        // Results Table
        String[] cols = {
                "ID", "Student ID", "Student Name", "Course Code",
                "Course Name", "Semester", "Marks", "Grade", "Grade Point"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIHelper.styleTable(resultTable);
        resultTable.getColumnModel().getColumn(0).setMaxWidth(55);
        resultTable.getColumnModel().getColumn(7).setCellRenderer(UIHelper.createGradeCellRenderer());
        card.add(UIHelper.wrapTable(resultTable), BorderLayout.CENTER);

        // Actions
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionBar.setOpaque(false);

        JButton editBtn = UIHelper.createPrimaryButton("Update Marks", UIHelper.IconType.EDIT);
        JButton deleteBtn = UIHelper.createDangerButton("Delete Result", UIHelper.IconType.DELETE);

        editBtn.addActionListener(e -> handleEditResult());
        deleteBtn.addActionListener(e -> handleDeleteResult());

        actionBar.add(editBtn);
        actionBar.add(deleteBtn);
        card.add(actionBar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private void searchByStudentId() {
        String id = studentIdSearchField.getText().trim();
        if (id.isEmpty()) {
            refreshData();
            return;
        }
        List<Result> matched = resultService.getResultsByStudentId(id);
        populateTable(matched);
        if (matched.isEmpty()) {
            Student s = studentService.getStudentById(id);
            if (s == null) {
                summaryBannerLabel.setText("No student found with ID: " + id);
                UIHelper.showInfo(this, "No Results Found", "No student or results found for Student ID: " + id);
            } else {
                summaryBannerLabel.setText(s.getFullName() + " (" + s.getStudentId() + ") has no recorded results yet.");
            }
        } else {
            Student s = studentService.getStudentById(id);
            double gpa = resultService.calculateGpa(id);
            String name = s != null ? s.getFullName() : id;
            summaryBannerLabel.setText(String.format(
                    "Results for %s (%s)  |  Courses: %d  |  Calculated GPA: %.2f / 4.00",
                    name, id.toUpperCase(), matched.size(), gpa));
        }
    }

    private Result getSelectedResult() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showError(this, "Please select a result row first.");
            return null;
        }
        int resultId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        return resultService.getResultById(resultId);
    }

    private void handleEditResult() {
        Result selected = getSelectedResult();
        if (selected == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        new EditResultDialog(owner, resultService, selected, refreshAllCallback).setVisible(true);
    }

    private void handleDeleteResult() {
        Result selected = getSelectedResult();
        if (selected == null) {
            return;
        }
        boolean confirmed = UIHelper.confirmAction(
                this,
                "Confirm Result Deletion",
                "Delete result for " + selected.getStudentId() + " in " + selected.getCourseCode() + "?");
        if (!confirmed) {
            return;
        }
        try {
            resultService.deleteResult(selected.getResultId());
            UIHelper.showSuccess(this, "Result deleted successfully.");
            refreshAllCallback.run();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    public final void refreshData() {
        String filterId = studentIdSearchField.getText().trim();
        if (!filterId.isEmpty()) {
            searchByStudentId();
            return;
        }
        List<Result> all = resultService.getAllResults();
        populateTable(all);
        summaryBannerLabel.setText("Showing " + all.size() + " academic result record(s)");
    }

    private void populateTable(List<Result> list) {
        tableModel.setRowCount(0);
        for (Result r : list) {
            Student s = studentService.getStudentById(r.getStudentId());
            String studentName = s != null ? s.getFullName() : "Unknown";
            tableModel.addRow(new Object[]{
                    r.getResultId(),
                    r.getStudentId(),
                    studentName,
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
