package com.studentmanagement.ui.panels;

import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.util.UIHelper;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Read-only personal profile and academic details view for a logged-in student.
 */
public class ProfilePanel extends JPanel {

    private final Student student;
    private final ResultService resultService;

    public ProfilePanel(Student student, ResultService resultService) {
        this.student = student;
        this.resultService = resultService;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIHelper.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("My Student Profile & Academic Details");
        title.setFont(UIHelper.FONT_PAGE_TITLE);
        title.setForeground(UIHelper.TEXT_DARK);
        JLabel sub = new JLabel("Official academic record (read-only view; contact Administration for updates)");
        sub.setFont(UIHelper.FONT_SUBTITLE);
        sub.setForeground(UIHelper.TEXT_MUTED);
        topBar.add(title, BorderLayout.NORTH);
        topBar.add(sub, BorderLayout.SOUTH);
        add(topBar, BorderLayout.NORTH);

        JPanel twoCol = new JPanel(new GridLayout(1, 2, 18, 0));
        twoCol.setOpaque(false);

        // Personal Information Card
        JPanel personalCard = UIHelper.createCardPanel(20);
        personalCard.setLayout(new BorderLayout(0, 14));
        JLabel pTitle = new JLabel("Personal Information");
        pTitle.setFont(UIHelper.FONT_SECTION_TITLE);
        pTitle.setForeground(UIHelper.PRIMARY_BLUE);
        personalCard.add(pTitle, BorderLayout.NORTH);

        JPanel personalGrid = new JPanel(new GridBagLayout());
        personalGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addInfoRow(personalGrid, gbc, 0, "Student ID", student.getStudentId());
        addInfoRow(personalGrid, gbc, 1, "Full Name", student.getFullName());
        addInfoRow(personalGrid, gbc, 2, "Email Address", student.getEmail());
        addInfoRow(personalGrid, gbc, 3, "Phone Number", student.getPhone());
        personalCard.add(personalGrid, BorderLayout.CENTER);

        // Academic Information Card (demonstrates polymorphic methods!)
        JPanel academicCard = UIHelper.createCardPanel(20);
        academicCard.setLayout(new BorderLayout(0, 14));
        JLabel aTitle = new JLabel("Academic Information");
        aTitle.setFont(UIHelper.FONT_SECTION_TITLE);
        aTitle.setForeground(UIHelper.PRIMARY_BLUE);
        academicCard.add(aTitle, BorderLayout.NORTH);

        List<Result> results = resultService.getResultsByStudentId(student.getStudentId());
        double gpa = resultService.calculateGpa(student.getStudentId());

        JPanel academicGrid = new JPanel(new GridBagLayout());
        academicGrid.setOpaque(false);
        GridBagConstraints agbc = new GridBagConstraints();
        agbc.insets = new Insets(8, 4, 8, 8);
        agbc.anchor = GridBagConstraints.WEST;
        agbc.fill = GridBagConstraints.HORIZONTAL;

        addInfoRow(academicGrid, agbc, 0, "Program Type", student.getStudentType());
        addInfoRow(academicGrid, agbc, 1, "Department", student.getDepartment());
        addInfoRow(academicGrid, agbc, 2, "Current Semester", "Semester " + student.getSemester());
        addInfoRow(academicGrid, agbc, 3, "Academic Details", student.getAcademicDetails());
        addInfoRow(academicGrid, agbc, 4, "Completed Courses", String.valueOf(results.size()));
        addInfoRow(academicGrid, agbc, 5, "Cumulative GPA",
                results.isEmpty() ? "No results yet" : String.format("%.2f / 4.00", gpa));
        academicCard.add(academicGrid, BorderLayout.CENTER);

        twoCol.add(personalCard);
        twoCol.add(academicCard);
        add(twoCol, BorderLayout.CENTER);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(UIHelper.FONT_BODY_BOLD);
        lbl.setForeground(UIHelper.TEXT_MUTED);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        JLabel val = new JLabel("<html><body style='width:220px'>" + escapeHtml(value) + "</body></html>");
        val.setFont(UIHelper.FONT_BODY);
        val.setForeground(UIHelper.TEXT_DARK);
        panel.add(val, gbc);
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
