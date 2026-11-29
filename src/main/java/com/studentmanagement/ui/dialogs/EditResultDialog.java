package com.studentmanagement.ui.dialogs;

import com.studentmanagement.model.Result;
import com.studentmanagement.service.GradeCalculator;
import com.studentmanagement.service.ResultService;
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

/**
 * Modal dialog for updating an existing academic result and recalculating grades automatically.
 */
public class EditResultDialog extends JDialog {

    private final ResultService resultService;
    private final Result existingResult;
    private final Runnable onUpdatedCallback;

    private JTextField studentIdField;
    private JTextField courseCodeField;
    private JTextField courseNameField;
    private JComboBox<Integer> semesterCombo;
    private JTextField marksField;
    private JLabel gradePreviewLabel;

    public EditResultDialog(Frame owner, ResultService resultService,
                            Result existingResult, Runnable onUpdatedCallback) {
        super(owner, "Update Academic Result", true);
        this.resultService = resultService;
        this.existingResult = existingResult;
        this.onUpdatedCallback = onUpdatedCallback;
        buildUI();
        populate();
    }

    private void buildUI() {
        setSize(500, 430);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIHelper.BG_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.NAVY_DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Update Marks & Result");
        title.setFont(UIHelper.FONT_SECTION_TITLE);
        title.setForeground(java.awt.Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel formPanel = UIHelper.createCardPanel(20);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        studentIdField = UIHelper.createTextField();
        studentIdField.setEditable(false);
        studentIdField.setBackground(UIHelper.BG_LIGHT);

        courseCodeField = UIHelper.createTextField();
        courseNameField = UIHelper.createTextField();
        Integer[] semesters = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        semesterCombo = UIHelper.createComboBox(semesters);
        marksField = UIHelper.createTextField();

        gradePreviewLabel = new JLabel();
        gradePreviewLabel.setFont(UIHelper.FONT_BODY_BOLD);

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
        addRow(formPanel, gbc, row++, UIHelper.createFormLabel("Student ID"), studentIdField);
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
        JButton saveBtn = UIHelper.createPrimaryButton("Update Result", UIHelper.IconType.EDIT);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> handleSave());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void populate() {
        studentIdField.setText(existingResult.getStudentId());
        courseCodeField.setText(existingResult.getCourseCode());
        courseNameField.setText(existingResult.getCourseName());
        semesterCombo.setSelectedItem(existingResult.getSemester());
        marksField.setText(String.valueOf(existingResult.getMarks()));
        updateGradePreview();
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
        String courseCode = courseCodeField.getText().trim();
        String courseName = courseNameField.getText().trim();
        int semester = (Integer) semesterCombo.getSelectedItem();
        String marksText = marksField.getText().trim();

        String error = ValidationUtil.validateResultInput(
                existingResult.getStudentId(), courseCode, courseName,
                String.valueOf(semester), marksText);
        if (error != null) {
            UIHelper.showError(this, error);
            return;
        }

        try {
            double marks = Double.parseDouble(marksText);
            resultService.updateResult(existingResult.getResultId(), courseCode, courseName, semester, marks);
            UIHelper.showSuccess(this, "Result updated and grade recalculated successfully.");
            if (onUpdatedCallback != null) {
                onUpdatedCallback.run();
            }
            dispose();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }
}
