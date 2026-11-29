package com.studentmanagement.ui.dialogs;

import com.studentmanagement.model.PostgraduateStudent;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.UndergraduateStudent;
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
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Modal dialog for updating an existing student's record.
 */
public class EditStudentDialog extends JDialog {

    private final StudentService studentService;
    private final Student originalStudent;
    private final Runnable onUpdatedCallback;

    private JComboBox<String> typeCombo;
    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> departmentCombo;
    private JComboBox<Integer> semesterCombo;
    private JLabel programDetailLabel;
    private JTextField programDetailField;

    public EditStudentDialog(Frame owner, StudentService studentService,
                             Student student, Runnable onUpdatedCallback) {
        super(owner, "Update Student Record", true);
        this.studentService = studentService;
        this.originalStudent = student;
        this.onUpdatedCallback = onUpdatedCallback;
        buildUI();
        populateFields();
    }

    private void buildUI() {
        setSize(520, 500);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIHelper.BG_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.NAVY_DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Update Student Information");
        title.setFont(UIHelper.FONT_SECTION_TITLE);
        title.setForeground(java.awt.Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel formPanel = UIHelper.createCardPanel(20);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        typeCombo = UIHelper.createComboBox(
                new String[]{UndergraduateStudent.TYPE_NAME, PostgraduateStudent.TYPE_NAME});
        idField = UIHelper.createTextField();
        idField.setEditable(false);
        idField.setBackground(UIHelper.BG_LIGHT);

        nameField = UIHelper.createTextField();
        emailField = UIHelper.createTextField();
        phoneField = UIHelper.createTextField();

        List<String> depts = studentService.getAvailableDepartments();
        departmentCombo = UIHelper.createComboBox(depts.toArray(new String[0]));

        Integer[] semesters = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        semesterCombo = UIHelper.createComboBox(semesters);

        programDetailLabel = UIHelper.createFormLabel("Major Track");
        programDetailField = UIHelper.createTextField();

        typeCombo.addActionListener(e -> updateProgramLabel());

        int row = 0;
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Program Type *"), typeCombo);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Student ID"), idField);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Full Name *"), nameField);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Email Address *"), emailField);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Phone Number *"), phoneField);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Department *"), departmentCombo);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Semester *"), semesterCombo);
        addFormRow(formPanel, gbc, row, programDetailLabel, programDetailField);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIHelper.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(14, 16, 8, 16));
        wrapper.add(formPanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UIHelper.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 8, 16));
        JButton cancelBtn = UIHelper.createSecondaryButton("Cancel");
        JButton saveBtn = UIHelper.createPrimaryButton("Save Changes", UIHelper.IconType.EDIT);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> handleUpdate());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void populateFields() {
        typeCombo.setSelectedItem(originalStudent.getStudentType());
        idField.setText(originalStudent.getStudentId());
        nameField.setText(originalStudent.getFullName());
        emailField.setText(originalStudent.getEmail());
        phoneField.setText(originalStudent.getPhone());
        departmentCombo.setSelectedItem(originalStudent.getDepartment());
        semesterCombo.setSelectedItem(originalStudent.getSemester());
        programDetailField.setText(originalStudent.getProgramDetail());
        updateProgramLabel();
    }

    private void updateProgramLabel() {
        String selected = (String) typeCombo.getSelectedItem();
        if (PostgraduateStudent.TYPE_NAME.equals(selected)) {
            programDetailLabel.setText("Research Area");
        } else {
            programDetailLabel.setText("Major Track");
        }
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                            JLabel label, java.awt.Component input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(input, gbc);
    }

    private void handleUpdate() {
        String id = originalStudent.getStudentId();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String department = (String) departmentCombo.getSelectedItem();
        int semester = (Integer) semesterCombo.getSelectedItem();
        String detail = programDetailField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();

        String validationError = ValidationUtil.validateStudentInput(
                id, name, email, phone, department, String.valueOf(semester));
        if (validationError != null) {
            UIHelper.showError(this, validationError);
            return;
        }

        try {
            Student updated;
            if (PostgraduateStudent.TYPE_NAME.equals(type)) {
                updated = new PostgraduateStudent(id, name, email, phone, department, semester, detail);
            } else {
                updated = new UndergraduateStudent(id, name, email, phone, department, semester, detail);
            }
            studentService.updateStudent(updated);
            UIHelper.showSuccess(this, "Student record updated successfully.");
            if (onUpdatedCallback != null) {
                onUpdatedCallback.run();
            }
            dispose();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }
}
