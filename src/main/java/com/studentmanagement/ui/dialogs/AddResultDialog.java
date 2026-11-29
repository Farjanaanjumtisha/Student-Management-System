package com.studentmanagement.ui.dialogs;

import com.studentmanagement.model.Student;
import com.studentmanagement.service.GradeCalculator;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.util.UIHelper;
import com.studentmanagement.util.ValidationUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Modal dialog for adding an academic result with live automatic grade calculation preview.
 */
public class AddResultDialog extends JDialog {

    private final StudentService studentService;
    private final ResultService resultService;
    private final Runnable onSavedCallback;

    private JComboBox<String> studentCombo;
    private JTextField courseCodeField;
    private JTextField courseNameField;
    private JComboBox<Integer> semesterCombo;
    private JTextField marksField;
    private JLabel gradePreviewLabel;

    public AddResultDialog(Frame owner, StudentService studentService,
                           ResultService resultService, Runnable onSavedCallback) {
        this(owner, studentService, resultService, null, onSavedCallback);
    }

    public AddResultDialog(Frame owner, StudentService studentService, ResultService resultService,
                           String preselectedStudentId, Runnable onSavedCallback) {
        super(owner, "Add Academic Result", true);
        this.studentService = studentService;
        this.resultService = resultService;
        this.onSavedCallback = onSavedCallback;
        buildUI(preselectedStudentId);
    }

    private void buildUI(String preselectedStudentId) {
        setSize(520, 440);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIHelper.BG_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.NAVY_DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Add Student Result");
        title.setFont(UIHelper.FONT_SECTION_TITLE);
        title.setForeground(java.awt.Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel formPanel = UIHelper.createCardPanel(20);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        List<Student> students = studentService.getAllStudents();
        String[] studentOptions = new String[students.size()];
        int selectedIndex = 0;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            studentOptions[i] = s.getStudentId() + " - " + s.getFullName();
            if (preselectedStudentId != null && s.getStudentId().equalsIgnoreCase(preselectedStudentId)) {
                selectedIndex = i;
            }
        }
        studentCombo = UIHelper.createComboBox(studentOptions);
        if (studentOptions.length > 0) {
            studentCombo.setSelectedIndex(selectedIndex);
        }

        courseCodeField = UIHelper.createTextField();
        courseNameField = UIHelper.createTextField();
        Integer[] semesters = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        semesterCombo = UIHelper.createComboBox(semesters);
        marksField = UIHelper.createTextField();

        gradePreviewLabel = new JLabel("Enter marks (0-100) to preview grade");
        gradePreviewLabel.setFont(UIHelper.FONT_BODY_BOLD);
        gradePreviewLabel.setForeground(UIHelper.TEXT_MUTED);

        marksField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateGradePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateGradePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateGradePreview();
            }
        });

        int row = 0;
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Student *"), studentCombo);
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Course Code *"), courseCodeField);
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Course Name *"), courseNameField);
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Semester *"), semesterCombo);
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Marks (0-100) *"), marksField);
        addRow(formPanel, gbc, row, UIHelper.createFormLabel("Calculated Grade"), gradePreviewLabel);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIHelper.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(14, 16, 8, 16));
        wrapper.add(formPanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UIHelper.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 8, 16));
        JButton cancelBtn = UIHelper.createSecondaryButton("Cancel");
        JButton saveBtn = UIHelper.createPrimaryButton("Save Result", UIHelper.IconType.ADD);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> handleSave());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
                        JLabel label, java.awt.Component input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(input, gbc);
    }

    private void updateGradePreview() {
        String text = marksField.getText().trim();
        if (text.isEmpty()) {
            gradePreviewLabel.setText("Enter marks (0-100) to preview grade");
            gradePreviewLabel.setForeground(UIHelper.TEXT_MUTED);
            return;
        }
        try {
            double marks = Double.parseDouble(text);
            GradeCalculator.GradeEvaluation eval = GradeCalculator.evaluate(marks);
            gradePreviewLabel.setText(String.format("Grade: %s   |   Point: %.2f",
                    eval.getLetterGrade(), eval.getGradePoint()));
            gradePreviewLabel.setForeground(eval.isPassing() ? UIHelper.SUCCESS_GREEN : UIHelper.ERROR_RED);
        } catch (Exception ex) {
            gradePreviewLabel.setText("Invalid marks (must be 0 - 100)");
            gradePreviewLabel.setForeground(UIHelper.ERROR_RED);
        }
    }

    private void handleSave() {
        if (studentCombo.getItemCount() == 0) {
            UIHelper.showError(this, "No registered students found. Please add a student first.");
            return;
        }

        String selectedItem = (String) studentCombo.getSelectedItem();
        String studentId = selectedItem.split(" - ", 2)[0].trim();
        String courseCode = courseCodeField.getText().trim();
        String courseName = courseNameField.getText().trim();
        int semester = (Integer) semesterCombo.getSelectedItem();
        String marksText = marksField.getText().trim();

        String error = ValidationUtil.validateResultInput(
                studentId, courseCode, courseName, String.valueOf(semester), marksText);
        if (error != null) {
            UIHelper.showError(this, error);
            return;
        }

        try {
            double marks = Double.parseDouble(marksText);
            resultService.addResult(studentId, courseCode, courseName, semester, marks);
            UIHelper.showSuccess(this, "Result saved and grade calculated successfully.");
            if (onSavedCallback != null) {
                onSavedCallback.run();
            }
            dispose();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }
}
