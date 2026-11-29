package com.studentmanagement.ui.dialogs;

import com.studentmanagement.database.DatabaseInitializer;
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
 * Modal dialog for registering a new Undergraduate or Postgraduate student.
 */
public class AddStudentDialog extends JDialog {

    private final StudentService studentService;
    private final Runnable onSavedCallback;

    private JComboBox<String> typeCombo;
    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> departmentCombo;
    private JComboBox<Integer> semesterCombo;
    private JLabel programDetailLabel;
    private JTextField programDetailField;

    public AddStudentDialog(Frame owner, StudentService studentService, Runnable onSavedCallback) {
        super(owner, "Register New Student", true);
        this.studentService = studentService;
        this.onSavedCallback = onSavedCallback;
        buildUI();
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
        JLabel title = new JLabel("Register New Student");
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
        nameField = UIHelper.createTextField();
        emailField = UIHelper.createTextField();
        phoneField = UIHelper.createTextField();

        List<String> depts = studentService.getAvailableDepartments();
        depts.add(0, "Select Department");
        departmentCombo = UIHelper.createComboBox(depts.toArray(new String[0]));

        Integer[] semesters = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        semesterCombo = UIHelper.createComboBox(semesters);

        programDetailLabel = UIHelper.createFormLabel("Major Track");
        programDetailField = UIHelper.createTextField();

        typeCombo.addActionListener(e -> {
            String selected = (String) typeCombo.getSelectedItem();
            if (PostgraduateStudent.TYPE_NAME.equals(selected)) {
                programDetailLabel.setText("Research Area");
            } else {
                programDetailLabel.setText("Major Track");
            }
        });

        int row = 0;
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Program Type *"), typeCombo);
        addFormRow(formPanel, gbc, row++, UIHelper.createFormLabel("Student ID *"), idField);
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
        JButton saveBtn = UIHelper.createPrimaryButton("Save Student", UIHelper.IconType.ADD);

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> handleSave());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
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

    private void handleSave() {
        String id = idField.getText().trim();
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
            Student student;
            if (PostgraduateStudent.TYPE_NAME.equals(type)) {
                student = new PostgraduateStudent(id, name, email, phone, department, semester, detail);
            } else {
                student = new UndergraduateStudent(id, name, email, phone, department, semester, detail);
            }
            studentService.registerStudent(student);
            UIHelper.showSuccess(this,
                    "Student registered successfully.\n\n"
                            + "Student Portal Login Created:\n"
                            + "Username: " + student.getStudentId() + "\n"
                            + "Default Password: " + DatabaseInitializer.DEFAULT_STUDENT_PASSWORD);
            if (onSavedCallback != null) {
                onSavedCallback.run();
            }
            dispose();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }
}
