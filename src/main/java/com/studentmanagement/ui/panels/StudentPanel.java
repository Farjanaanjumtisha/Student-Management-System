package com.studentmanagement.ui.panels;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.dialogs.AddStudentDialog;
import com.studentmanagement.ui.dialogs.EditStudentDialog;
import com.studentmanagement.ui.dialogs.StudentDetailsDialog;
import com.studentmanagement.util.UIHelper;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;

/**
 * Admin panel for viewing, filtering, registering, editing, and safely deleting students.
 */
public class StudentPanel extends JPanel {

    private final StudentService studentService;
    private final ResultService resultService;
    private final Runnable refreshAllCallback;

    private JTextField searchField;
    private JComboBox<String> departmentFilter;
    private JComboBox<String> semesterFilter;
    private JComboBox<String> typeFilter;
    private JLabel countLabel;
    private DefaultTableModel tableModel;
    private JTable studentTable;

    public StudentPanel(StudentService studentService, ResultService resultService,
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

        // Top Bar: Title + Add Student Button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel(new BorderLayout());
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Student Directory & Management");
        title.setFont(UIHelper.FONT_PAGE_TITLE);
        title.setForeground(UIHelper.TEXT_DARK);
        countLabel = new JLabel("0 students");
        countLabel.setFont(UIHelper.FONT_SUBTITLE);
        countLabel.setForeground(UIHelper.TEXT_MUTED);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(countLabel, BorderLayout.SOUTH);

        JButton addBtn = UIHelper.createPrimaryButton("Add Student", UIHelper.IconType.ADD);
        addBtn.addActionListener(e -> {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new AddStudentDialog(owner, studentService, refreshAllCallback).setVisible(true);
        });

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Main Content Card
        JPanel card = UIHelper.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 12));

        // Filter & Search Row
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setOpaque(false);

        searchField = UIHelper.createTextField();
        searchField.setColumns(18);
        searchField.setToolTipText("Search by Student ID, Name, or Department");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });

        departmentFilter = UIHelper.createComboBox(buildDepartmentFilterOptions());
        semesterFilter = UIHelper.createComboBox(new String[]{
                "All Semesters", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
                "Semester 5", "Semester 6", "Semester 7", "Semester 8",
                "Semester 9", "Semester 10", "Semester 11", "Semester 12"
        });
        typeFilter = UIHelper.createComboBox(new String[]{
                "All Types", UndergraduateStudent.TYPE_NAME, PostgraduateStudent.TYPE_NAME
        });

        departmentFilter.addActionListener(e -> applyFilters());
        semesterFilter.addActionListener(e -> applyFilters());
        typeFilter.addActionListener(e -> applyFilters());

        JButton resetBtn = UIHelper.createSecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            departmentFilter.setSelectedIndex(0);
            semesterFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            applyFilters();
        });

        filterBar.add(UIHelper.createFormLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(departmentFilter);
        filterBar.add(semesterFilter);
        filterBar.add(typeFilter);
        filterBar.add(resetBtn);
        card.add(filterBar, BorderLayout.NORTH);

        // Students Table
        String[] cols = {"Student ID", "Full Name", "Program Type", "Department", "Semester", "Email", "Phone"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIHelper.styleTable(studentTable);
        card.add(UIHelper.wrapTable(studentTable), BorderLayout.CENTER);

        // Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionBar.setOpaque(false);

        JButton viewBtn = UIHelper.createSecondaryButton("View Details", UIHelper.IconType.VIEW);
        JButton editBtn = UIHelper.createPrimaryButton("Edit Selected", UIHelper.IconType.EDIT);
        JButton deleteBtn = UIHelper.createDangerButton("Delete Selected", UIHelper.IconType.DELETE);

        viewBtn.addActionListener(e -> handleViewDetails());
        editBtn.addActionListener(e -> handleEditStudent());
        deleteBtn.addActionListener(e -> handleDeleteStudent());

        actionBar.add(viewBtn);
        actionBar.add(editBtn);
        actionBar.add(deleteBtn);
        card.add(actionBar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private String[] buildDepartmentFilterOptions() {
        List<String> depts = studentService.getAvailableDepartments();
        depts.add(0, "All Departments");
        return depts.toArray(new String[0]);
    }

    private Student getSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            UIHelper.showError(this, "Please select a student from the table first.");
            return null;
        }
        String studentId = tableModel.getValueAt(selectedRow, 0).toString();
        return studentService.getStudentById(studentId);
    }

    private void handleViewDetails() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        new StudentDetailsDialog(owner, selected, resultService).setVisible(true);
    }

    private void handleEditStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        new EditStudentDialog(owner, studentService, selected, refreshAllCallback).setVisible(true);
    }

    private void handleDeleteStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }

        int relatedResults = resultService.getResultsByStudentId(selected.getStudentId()).size();
        String message = "Are you sure you want to delete student:\n"
                + selected.getFullName() + " (" + selected.getStudentId() + ")?\n\n"
                + (relatedResults > 0
                ? "Note: " + relatedResults + " academic result record(s) belonging ONLY to this student will also be removed."
                : "No academic result records are attached to this student.");

        if (!UIHelper.confirmAction(this, "Confirm Student Deletion", message)) {
            return;
        }

        try {
            int removed = studentService.deleteStudent(selected.getStudentId());
            UIHelper.showSuccess(this,
                    "Deleted student " + selected.getStudentId() + " (" + removed + " related result(s) removed).");
            refreshAllCallback.run();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    public final void refreshData() {
        Object currentDept = departmentFilter.getSelectedItem();
        departmentFilter.removeAllItems();
        for (String d : buildDepartmentFilterOptions()) {
            departmentFilter.addItem(d);
        }
        if (currentDept != null) {
            departmentFilter.setSelectedItem(currentDept);
        }
        applyFilters();
    }

    private void applyFilters() {
        String query = searchField.getText();
        String dept = (String) departmentFilter.getSelectedItem();
        String sem = (String) semesterFilter.getSelectedItem();
        String type = (String) typeFilter.getSelectedItem();

        List<Student> list = studentService.filterStudents(query, dept, sem, type);
        tableModel.setRowCount(0);
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getFullName(),
                    s.getStudentType(),
                    s.getDepartment(),
                    "Semester " + s.getSemester(),
                    s.getEmail(),
                    s.getPhone()
            });
        }
        countLabel.setText("Showing " + list.size() + " of " + studentService.getTotalStudentCount() + " registered students");
    }
}
