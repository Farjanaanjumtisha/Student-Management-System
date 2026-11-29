package com.studentmanagement.ui.dialogs;

import com.studentmanagement.model.Result;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.util.UIHelper;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;

/**
 * Displays complete details of a student (using polymorphic {@link Student#displayStudentInformation()})
 * along with their academic results and cumulative GPA.
 */
public class StudentDetailsDialog extends JDialog {

    public StudentDetailsDialog(Frame owner, Student student, ResultService resultService) {
        super(owner, "Student Academic Profile - " + student.getStudentId(), true);
        setSize(680, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(UIHelper.BG_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.NAVY_DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel(student.getFullName() + " (" + student.getStudentId() + ")");
        title.setFont(UIHelper.FONT_SECTION_TITLE);
        title.setForeground(java.awt.Color.WHITE);
        JLabel badge = new JLabel(student.getStudentType());
        badge.setFont(UIHelper.FONT_BODY_BOLD);
        badge.setForeground(new java.awt.Color(147, 197, 253));
        header.add(title, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(UIHelper.BG_LIGHT);
        content.setBorder(new EmptyBorder(12, 16, 8, 16));

        JPanel infoCard = UIHelper.createCardPanel(14);
        infoCard.setLayout(new BorderLayout());
        JTextArea infoArea = new JTextArea(student.displayStudentInformation());
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        infoArea.setForeground(UIHelper.TEXT_DARK);
        infoArea.setBackground(UIHelper.CARD_WHITE);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoCard.add(infoArea, BorderLayout.CENTER);
        content.add(infoCard, BorderLayout.NORTH);

        JPanel resultsCard = UIHelper.createCardPanel(14);
        resultsCard.setLayout(new BorderLayout(0, 8));

        List<Result> results = resultService.getResultsByStudentId(student.getStudentId());
        double gpa = resultService.calculateGpa(student.getStudentId());

        JPanel resHeader = new JPanel(new BorderLayout());
        resHeader.setOpaque(false);
        JLabel resTitle = new JLabel("Academic Results (" + results.size() + " courses)");
        resTitle.setFont(UIHelper.FONT_BODY_BOLD);
        resTitle.setForeground(UIHelper.TEXT_DARK);
        JLabel gpaLabel = new JLabel(results.isEmpty()
                ? "GPA: N/A"
                : String.format("Cumulative GPA: %.2f / 4.00", gpa));
        gpaLabel.setFont(UIHelper.FONT_BODY_BOLD);
        gpaLabel.setForeground(UIHelper.PRIMARY_BLUE);
        resHeader.add(resTitle, BorderLayout.WEST);
        resHeader.add(gpaLabel, BorderLayout.EAST);
        resultsCard.add(resHeader, BorderLayout.NORTH);

        String[] cols = {"Course Code", "Course Name", "Semester", "Marks", "Grade", "Grade Point"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Result r : results) {
            model.addRow(new Object[]{
                    r.getCourseCode(),
                    r.getCourseName(),
                    r.getSemester(),
                    String.format("%.1f", r.getMarks()),
                    r.getGrade(),
                    String.format("%.2f", r.getGradePoint())
            });
        }
        JTable table = new JTable(model);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(UIHelper.createGradeCellRenderer());
        JScrollPane scroll = UIHelper.wrapTable(table);
        resultsCard.add(scroll, BorderLayout.CENTER);

        content.add(resultsCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UIHelper.BG_LIGHT);
        footer.setBorder(new EmptyBorder(0, 16, 10, 16));
        JButton closeBtn = UIHelper.createPrimaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }
}
