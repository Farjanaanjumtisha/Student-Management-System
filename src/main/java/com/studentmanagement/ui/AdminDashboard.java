package com.studentmanagement.ui;

import com.studentmanagement.model.UserAccount;
import com.studentmanagement.service.AuthService;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.panels.DashboardPanel;
import com.studentmanagement.ui.panels.ResultPanel;
import com.studentmanagement.ui.panels.SearchPanel;
import com.studentmanagement.ui.panels.StudentPanel;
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
 * Main Administrator workspace featuring sidebar navigation, top header,
 * and live-synchronized management panels.
 */
public class AdminDashboard extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_STUDENTS = "STUDENTS";
    private static final String CARD_RESULTS = "RESULTS";
    private static final String CARD_SEARCH = "SEARCH";

    private final UserAccount adminAccount;
    private final AuthService authService;
    private final StudentService studentService;
    private final ResultService resultService;

    private CardLayout cardLayout;
    private JPanel contentContainer;
    private JLabel headerSectionLabel;

    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private ResultPanel resultPanel;
    private SearchPanel searchPanel;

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

    public AdminDashboard(UserAccount adminAccount, AuthService authService,
                          StudentService studentService, ResultService resultService) {
        this.adminAccount = adminAccount;
        this.authService = authService;
        this.studentService = studentService;
        this.resultService = resultService;
        buildUI();
        navigateTo(CARD_DASHBOARD);
    }

    private void buildUI() {
        setTitle("Student Management System - Administrator Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 640));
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
        JLabel brandTitle = new JLabel("<html><b>SMS Portal</b><br><span style='font-size:10px;color:#94A3B8;'>Admin Console</span></html>");
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setFont(UIHelper.FONT_BODY);
        brandBox.add(logo, BorderLayout.WEST);
        brandBox.add(brandTitle, BorderLayout.CENTER);
        sidebar.add(brandBox);

        sidebar.add(Box.createVerticalStrut(10));

        addNavButton(sidebar, CARD_DASHBOARD, "Dashboard", UIHelper.IconType.DASHBOARD, "Administrator Dashboard");
        addNavButton(sidebar, CARD_STUDENTS, "Manage Students", UIHelper.IconType.STUDENTS, "Student Management");
        addNavButton(sidebar, CARD_RESULTS, "Manage Results", UIHelper.IconType.RESULTS, "Academic Results & Grades");
        addNavButton(sidebar, CARD_SEARCH, "Search Students", UIHelper.IconType.SEARCH, "Search Student Records");

        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = UIHelper.createSidebarButton("Logout", UIHelper.IconType.LOGOUT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // Right Main Area (Header + CardLayout)
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UIHelper.BG_LIGHT);

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setPreferredSize(new Dimension(0, 62));
        topHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.BORDER_SUBTLE),
                new EmptyBorder(0, 24, 0, 24)
        ));

        headerSectionLabel = new JLabel("Administrator Dashboard");
        headerSectionLabel.setFont(UIHelper.FONT_APP_TITLE);
        headerSectionLabel.setForeground(UIHelper.TEXT_DARK);

        JLabel adminBadge = new JLabel("Signed in as: " + adminAccount.getUsername() + " (Administrator)");
        adminBadge.setFont(UIHelper.FONT_BODY_BOLD);
        adminBadge.setForeground(UIHelper.PRIMARY_BLUE);

        topHeader.add(headerSectionLabel, BorderLayout.WEST);
        topHeader.add(adminBadge, BorderLayout.EAST);
        rightArea.add(topHeader, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UIHelper.BG_LIGHT);

        dashboardPanel = new DashboardPanel(studentService, resultService, this::navigateTo, this::refreshAllPanels);
        studentPanel = new StudentPanel(studentService, resultService, this::refreshAllPanels);
        resultPanel = new ResultPanel(studentService, resultService, this::refreshAllPanels);
        searchPanel = new SearchPanel(studentService, resultService, true, this::refreshAllPanels);

        contentContainer.add(dashboardPanel, CARD_DASHBOARD);
        contentContainer.add(studentPanel, CARD_STUDENTS);
        contentContainer.add(resultPanel, CARD_RESULTS);
        contentContainer.add(searchPanel, CARD_SEARCH);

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

    public void navigateTo(String cardKey) {
        cardLayout.show(contentContainer, cardKey);
        for (Map.Entry<String, NavItem> entry : navItems.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            NavItem item = entry.getValue();
            UIHelper.setSidebarButtonActive(item.button, item.iconType, active);
            if (active) {
                headerSectionLabel.setText(item.headerTitle);
            }
        }
        refreshAllPanels();
    }

    public void refreshAllPanels() {
        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }
        if (studentPanel != null) {
            studentPanel.refreshData();
        }
        if (resultPanel != null) {
            resultPanel.refreshData();
        }
        if (searchPanel != null) {
            searchPanel.refreshData();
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
