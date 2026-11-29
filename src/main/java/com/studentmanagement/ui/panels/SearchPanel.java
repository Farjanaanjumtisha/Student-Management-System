package com.studentmanagement.ui.panels;

import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.dialogs.EditStudentDialog;
import com.studentmanagement.ui.dialogs.StudentDetailsDialog;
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
 * Student search panel.
 *
 * <p>In {@code adminMode = true}, shows full contact details and admin actions.
 * In {@code adminMode = false} (Student portal), hides private contact information
 * (email/phone) and hides all administrative modification controls.
 */
public class SearchPanel extends JPanel {

    private final StudentService studentService;
    private final ResultService resultService;
    private final boolean adminMode;
    private final Runnable refreshAllCallback;

    private JTextField queryField;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;
    private JTable resultTable;

    public SearchPanel(StudentService studentService, ResultService resultService,
                       boolean adminMode, Runnable refreshAllCallback) {
        this.studentService = studentService;
        this.resultService = resultService;
        this.adminMode = adminMode;
        this.refreshAllCallback = refreshAllCallback;
        buildUI();
        refreshData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UIHelper.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel(adminMode ? "Search Students" : "Student Academic Directory");
        title.setFont(UIHelper.FONT_PAGE_TITLE);
        title.setForeground(UIHelper.TEXT_DARK);
        statusLabel = new JLabel(adminMode
                ? "Search by Student ID, Full Name, or Department"
                : "Permitted public directory (private contact details are protected)");
        statusLabel.setFont(UIHelper.FONT_SUBTITLE);
        statusLabel.setForeground(UIHelper.TEXT_MUTED);
        topBar.add(title, BorderLayout.NORTH);
        topBar.add(statusLabel, BorderLayout.SOUTH);
        add(topBar, BorderLayout.NORTH);

        JPanel card = UIHelper.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 12));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchRow.setOpaque(false);
        queryField = UIHelper.createTextField();
        queryField.setColumns(26);
        queryField.addActionListener(e -> executeSearch());

        JButton searchBtn = UIHelper.createPrimaryButton("Search", UIHelper.IconType.SEARCH);
        JButton clearBtn = UIHelper.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> executeSearch());
        clearBtn.addActionListener(e -> {
            queryField.setText("");
            refreshData();
        });

        searchRow.add(UIHelper.createFormLabel("Student ID or Name:"));
        searchRow.add(queryField);
        searchRow.add(searchBtn);
        searchRow.add(clearBtn);
        card.add(searchRow, BorderLayout.NORTH);

        String[] cols = adminMode
                ? new String[]{"Student ID", "Full Name", "Program Type", "Department", "Semester", "Email", "Phone"}
                : new String[]{"Student ID", "Full Name", "Program Type", "Department", "Semester"};

        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIHelper.styleTable(resultTable);
        card.add(UIHelper.wrapTable(resultTable), BorderLayout.CENTER);

        if (adminMode) {
            JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
            actionBar.setOpaque(false);
            JButton viewBtn = UIHelper.createSecondaryButton("View Full Details", UIHelper.IconType.VIEW);
            JButton editBtn = UIHelper.createPrimaryButton("Edit Selected", UIHelper.IconType.EDIT);

            viewBtn.addActionListener(e -> {
                Student s = getSelectedStudent();
                if (s != null) {
                    Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
                    new StudentDetailsDialog(owner, s, resultService).setVisible(true);
                }
            });
            editBtn.addActionListener(e -> {
                Student s = getSelectedStudent();
                if (s != null) {
                    Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
                    new EditStudentDialog(owner, studentService, s, refreshAllCallback).setVisible(true);
                }
            });

            actionBar.add(viewBtn);
            actionBar.add(editBtn);
            card.add(actionBar, BorderLayout.SOUTH);
        }

        add(card, BorderLayout.CENTER);
    }

    private Student getSelectedStudent() {
        int row = resultTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showError(this, "Please select a student row first.");
            return null;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        return studentService.getStudentById(id);
    }

    private void executeSearch() {
        String query = queryField.getText().trim();
        List<Student> matches = studentService.searchStudents(query);
        populateTable(matches);

        if (matches.isEmpty()) {
            statusLabel.setText("No student found matching \"" + query + "\".");
            statusLabel.setForeground(UIHelper.ERROR_RED);
            UIHelper.showInfo(this, "No Match Found",
                    "No student record matched \"" + query + "\".");
        } else {
            statusLabel.setText("Found " + matches.size() + " matching student record(s).");
            statusLabel.setForeground(UIHelper.SUCCESS_GREEN);
        }
    }

    public final void refreshData() {
        String query = queryField.getText().trim();
        List<Student> list = studentService.searchStudents(query);
        populateTable(list);
        statusLabel.setText(adminMode
                ? "Showing " + list.size() + " student record(s)"
                : "Permitted public directory (" + list.size() + " student(s)) - private details hidden");
        statusLabel.setForeground(UIHelper.TEXT_MUTED);
    }

    private void populateTable(List<Student> list) {
        tableModel.setRowCount(0);
        for (Student s : list) {
            if (adminMode) {
                tableModel.addRow(new Object[]{
                        s.getStudentId(),
                        s.getFullName(),
                        s.getStudentType(),
                        s.getDepartment(),
                        "Semester " + s.getSemester(),
                        s.getEmail(),
                        s.getPhone()
                });
            } else {
                tableModel.addRow(new Object[]{
                        s.getStudentId(),
                        s.getFullName(),
                        s.getStudentType(),
                        s.getDepartment(),
                        "Semester " + s.getSemester()
                });
            }
        }
    }
}
