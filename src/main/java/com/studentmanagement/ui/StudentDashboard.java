package com.studentmanagement.ui;

import com.studentmanagement.model.Student;
import com.studentmanagement.service.AuthService;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.panels.ProfilePanel;
import com.studentmanagement.ui.panels.SearchPanel;
import com.studentmanagement.ui.panels.StudentResultsPanel;
import com.studentmanagement.util.UIHelper;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Student-facing portal allowing read-only access to personal profile, academic details,
 * examination results, GPA, and a privacy-safe student directory search.
 * Administrator actions are strictly excluded.
 */
public class StudentDashboard extends JFrame {

    private static final String CARD_PROFILE = "PROFILE";
    private static final String CARD_RESULTS = "RESULTS";
    private static final String CARD_DIRECTORY = "DIRECTORY";

    private final Student student;
    private final AuthService authService;
    private final StudentService studentService;
    private final ResultService resultService;

    private CardLayout cardLayout;
    private JPanel contentContainer;
    private JLabel headerSectionLabel;
    private SearchPanel directoryPanel;

    private final Map<String, NavItem> navItems = new LinkedHashMap<>();

    private static final class NavItem {
        final JButton button;
        final UIHelper.IconType iconType;
        final String headerTitle;

        NavItem(JButton button, UIHelper.IconType iconType, String headerTitle) {
            this.button = button;
            this.iconType = iconType;
            this.headerTitle = headerTitle;
        }
    }

    public StudentDashboard(Student student, AuthService authService,
                            StudentService studentService, ResultService resultService) {
        this.student = student;
        this.authService = authService;
        this.studentService = studentService;
        this.resultService = resultService;
        buildUI();
        navigateTo(CARD_PROFILE);
    }

    private void buildUI() {
        setTitle("Student Management System - Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIHelper.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 14, 20, 14));

        JPanel brandBox = new JPanel(new BorderLayout(10, 0));
        brandBox.setOpaque(false);
        brandBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        brandBox.setBorder(new EmptyBorder(0, 6, 16, 6));
        JLabel logo = new JLabel(UIHelper.createIcon(UIHelper.IconType.LOGO, 28, new Color(96, 165, 250)));
        JLabel brandTitle = new JLabel("<html><b>SMS Portal</b><br><span style='font-size:10px;color:#94A3B8;'>Student View</span></html>");
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setFont(UIHelper.FONT_BODY);
        brandBox.add(logo, BorderLayout.WEST);
        brandBox.add(brandTitle, BorderLayout.CENTER);
        sidebar.add(brandBox);

        sidebar.add(Box.createVerticalStrut(10));

        addNavButton(sidebar, CARD_PROFILE, "Profile & Academics", UIHelper.IconType.PROFILE,
                "Welcome, " + student.getFullName());
        addNavButton(sidebar, CARD_RESULTS, "My Results & GPA", UIHelper.IconType.RESULTS,
                "My Examination Results");
        addNavButton(sidebar, CARD_DIRECTORY, "Student Directory", UIHelper.IconType.SEARCH,
                "Permitted Student Directory");

        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = UIHelper.createSidebarButton("Logout", UIHelper.IconType.LOGOUT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // Right Main Area
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UIHelper.BG_LIGHT);

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setPreferredSize(new Dimension(0, 62));
        topHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.BORDER_SUBTLE),
                new EmptyBorder(0, 24, 0, 24)
        ));

        headerSectionLabel = new JLabel("Welcome, " + student.getFullName());
        headerSectionLabel.setFont(UIHelper.FONT_APP_TITLE);
        headerSectionLabel.setForeground(UIHelper.TEXT_DARK);

        JLabel studentBadge = new JLabel(
                student.getStudentId() + "  |  " + student.getStudentType() + "  |  " + student.getDepartment());
        studentBadge.setFont(UIHelper.FONT_BODY_BOLD);
        studentBadge.setForeground(UIHelper.PRIMARY_BLUE);

        topHeader.add(headerSectionLabel, BorderLayout.WEST);
        topHeader.add(studentBadge, BorderLayout.EAST);
        rightArea.add(topHeader, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UIHelper.BG_LIGHT);

        ProfilePanel profilePanel = new ProfilePanel(student, resultService);
        StudentResultsPanel resultsPanel = new StudentResultsPanel(student, resultService);
        directoryPanel = new SearchPanel(studentService, resultService, false, null);

        contentContainer.add(profilePanel, CARD_PROFILE);
        contentContainer.add(resultsPanel, CARD_RESULTS);
        contentContainer.add(directoryPanel, CARD_DIRECTORY);

        rightArea.add(contentContainer, BorderLayout.CENTER);
        add(rightArea, BorderLayout.CENTER);
    }

    private void addNavButton(JPanel sidebar, String cardKey, String text,
                              UIHelper.IconType iconType, String headerTitle) {
        JButton btn = UIHelper.createSidebarButton(text, iconType);
        btn.addActionListener(e -> navigateTo(cardKey));
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
        navItems.put(cardKey, new NavItem(btn, iconType, headerTitle));
    }

    private void navigateTo(String cardKey) {
        cardLayout.show(contentContainer, cardKey);
        for (Map.Entry<String, NavItem> entry : navItems.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            NavItem item = entry.getValue();
            UIHelper.setSidebarButtonActive(item.button, item.iconType, active);
            if (active) {
                headerSectionLabel.setText(item.headerTitle);
            }
        }
        if (CARD_DIRECTORY.equals(cardKey) && directoryPanel != null) {
            directoryPanel.refreshData();
        }
    }

    private void handleLogout() {
        boolean confirm = UIHelper.confirmAction(this, "Logout", "Return to the login screen?");
        if (confirm) {
            new LoginFrame(authService, studentService, resultService).setVisible(true);
            dispose();
        }
    }
}
