package com.studentmanagement.util;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Centralized UI theme, colors, typography, custom vector icons, and Swing component builders.
 */
public final class UIHelper {

    // Color Palette
    public static final Color NAVY_DARK = new Color(15, 23, 42);
    public static final Color NAVY_SURFACE = new Color(30, 41, 59);
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    public static final Color PRIMARY_BLUE_HOVER = new Color(29, 78, 216);
    public static final Color BG_LIGHT = new Color(241, 245, 249);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color BORDER_SUBTLE = new Color(226, 232, 240);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color SUCCESS_GREEN = new Color(22, 163, 74);
    public static final Color SUCCESS_GREEN_HOVER = new Color(21, 128, 61);
    public static final Color ERROR_RED = new Color(220, 38, 38);
    public static final Color ERROR_RED_HOVER = new Color(185, 28, 28);
    public static final Color WARNING_AMBER = new Color(217, 119, 6);
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color TABLE_SELECTION = new Color(219, 234, 254);

    // Typography
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_APP_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_KPI_VALUE = new Font(FONT_FAMILY, Font.BOLD, 28);

    public enum IconType {
        LOGO,
        DASHBOARD,
        STUDENTS,
        RESULTS,
        SEARCH,
        PROFILE,
        LOGOUT,
        ADD,
        EDIT,
        DELETE,
        VIEW
    }

    private UIHelper() {
        // Utility class
    }

    /**
     * Configures clean system look-and-feel defaults before creating windows.
     */
    public static void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing L&F if system L&F is unavailable.
        }
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
    }

    /**
     * Creates a white card container with subtle rounded-look padding and border.
     */
    public static JPanel createCardPanel(int padding) {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(padding, padding, padding, padding)
        ));
        return panel;
    }

    /**
     * Creates a KPI summary card for the dashboard.
     */
    public static JPanel createStatCard(String title, JLabel valueLabel, JLabel subtitleLabel,
                                        Color accentColor, IconType iconType) {
        JPanel card = new JPanel(new BorderLayout(12, 8));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, accentColor),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BODY_BOLD);
        titleLbl.setForeground(TEXT_MUTED);
        topRow.add(titleLbl, BorderLayout.WEST);
        topRow.add(new JLabel(createIcon(iconType, 20, accentColor)), BorderLayout.EAST);

        valueLabel.setFont(FONT_KPI_VALUE);
        valueLabel.setForeground(TEXT_DARK);

        subtitleLabel.setFont(FONT_SMALL);
        subtitleLabel.setForeground(TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, null);
    }

    public static JButton createPrimaryButton(String text, IconType iconType) {
        return createStyledButton(text, PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE, iconType);
    }

    public static JButton createSuccessButton(String text, IconType iconType) {
        return createStyledButton(text, SUCCESS_GREEN, SUCCESS_GREEN_HOVER, Color.WHITE, iconType);
    }

    public static JButton createDangerButton(String text, IconType iconType) {
        return createStyledButton(text, ERROR_RED, ERROR_RED_HOVER, Color.WHITE, iconType);
    }

    public static JButton createSecondaryButton(String text) {
        return createSecondaryButton(text, null);
    }

    public static JButton createSecondaryButton(String text, IconType iconType) {
        JButton btn = createStyledButton(
                text, new Color(241, 245, 249), new Color(226, 232, 240), TEXT_DARK, iconType);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(8, 14, 8, 14)
        ));
        return btn;
    }

    private static JButton createStyledButton(String text, Color bg, Color hoverBg,
                                              Color fg, IconType iconType) {
        JButton button = new JButton(text);
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
        if (iconType != null) {
            button.setIcon(createIcon(iconType, 15, fg));
            button.setIconTextGap(8);
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
        return button;
    }

    /**
     * Creates a sidebar navigation button with active/inactive state support.
     */
    public static JButton createSidebarButton(String text, IconType iconType) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(NAVY_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 18, 12, 18));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setIcon(createIcon(iconType, 16, new Color(203, 213, 225)));
        btn.setIconTextGap(12);
        return btn;
    }

    public static void setSidebarButtonActive(JButton btn, IconType iconType, boolean active) {
        if (active) {
            btn.setBackground(PRIMARY_BLUE);
            btn.setForeground(Color.WHITE);
            btn.setIcon(createIcon(iconType, 16, Color.WHITE));
        } else {
            btn.setBackground(NAVY_DARK);
            btn.setForeground(new Color(203, 213, 225));
            btn.setIcon(createIcon(iconType, 16, new Color(203, 213, 225)));
        }
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleInputBorder(field);
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInputBorder(field);
        return field;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        return combo;
    }

    private static void styleInputBorder(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        Border line = BorderFactory.createLineBorder(new Color(203, 213, 225), 1);
        field.setBorder(BorderFactory.createCompoundBorder(line, new EmptyBorder(7, 10, 7, 10)));
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(TEXT_DARK);
        return label;
    }

    /**
     * Applies consistent professional styling to a JTable and its header.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(NAVY_SURFACE);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(NAVY_SURFACE);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(FONT_BODY_BOLD);
        headerRenderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        header.setDefaultRenderer(headerRenderer);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(TABLE_SELECTION);
                    c.setForeground(TEXT_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(TEXT_DARK);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    /**
     * Renders letter grades with semantic colors (Green for A/B, Amber for C/D, Red for F).
     */
    public static DefaultTableCellRenderer createGradeCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(FONT_BODY_BOLD);
                String grade = value == null ? "" : value.toString();
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                }
                if ("F".equalsIgnoreCase(grade)) {
                    c.setForeground(ERROR_RED);
                } else if (grade.startsWith("A") || grade.startsWith("B")) {
                    c.setForeground(SUCCESS_GREEN);
                } else {
                    c.setForeground(WARNING_AMBER);
                }
                return c;
            }
        };
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation / Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmAction(Component parent, String title, String message) {
        int choice = JOptionPane.showConfirmDialog(
                parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    /**
     * Draws clean vector icons programmatically with Java 2D so no external icon files or emojis are needed.
     */
    public static Icon createIcon(IconType type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(Math.max(1.5f, size / 10f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(x, y);

                int pad = Math.max(2, size / 8);
                int w = size - 2 * pad;
                int h = size - 2 * pad;

                switch (type) {
                    case LOGO:
                        int[] xs = {size / 2, size - 2, size / 2, 2};
                        int[] ys = {2, size / 2 - 2, size - 4, size / 2 - 2};
                        g2.fillPolygon(xs, ys, 4);
                        g2.drawLine(size / 4, size / 2 + 1, size / 4, size - 2);
                        g2.drawLine(size / 4, size - 2, size * 3 / 4, size - 2);
                        g2.drawLine(size * 3 / 4, size / 2 + 1, size * 3 / 4, size - 2);
                        break;
                    case DASHBOARD:
                        int box = (w - 2) / 2;
                        g2.drawRect(pad, pad, box, box);
                        g2.drawRect(pad + box + 2, pad, box, box);
                        g2.drawRect(pad, pad + box + 2, box, box);
                        g2.drawRect(pad + box + 2, pad + box + 2, box, box);
                        break;
                    case STUDENTS:
                        g2.drawOval(pad + w / 4, pad, w / 2, w / 2);
                        g2.drawArc(pad, pad + w / 2, w, h / 2 + 2, 0, 180);
                        break;
                    case RESULTS:
                        g2.drawRect(pad + 1, pad, w - 2, h);
                        g2.drawLine(pad + 4, pad + h / 3, pad + w - 4, pad + h / 3);
                        g2.drawLine(pad + 4, pad + (2 * h) / 3, pad + w - 4, pad + (2 * h) / 3);
                        break;
                    case SEARCH:
                        int r = (int) (w * 0.65);
                        g2.drawOval(pad, pad, r, r);
                        g2.drawLine(pad + r - 1, pad + r - 1, pad + w, pad + h);
                        break;
                    case PROFILE:
                        g2.drawRect(pad, pad + 1, w, h - 2);
                        g2.drawOval(pad + 3, pad + 4, w / 3, w / 3);
                        g2.drawLine(pad + w / 2 + 2, pad + 5, pad + w - 3, pad + 5);
                        g2.drawLine(pad + w / 2 + 2, pad + 9, pad + w - 3, pad + 9);
                        break;
                    case LOGOUT:
                        g2.drawLine(pad, pad, pad + w / 2, pad);
                        g2.drawLine(pad, pad, pad, pad + h);
                        g2.drawLine(pad, pad + h, pad + w / 2, pad + h);
                        g2.drawLine(pad + w / 3, size / 2, pad + w, size / 2);
                        g2.drawLine(pad + w - 3, size / 2 - 3, pad + w, size / 2);
                        g2.drawLine(pad + w - 3, size / 2 + 3, pad + w, size / 2);
                        break;
                    case ADD:
                        g2.drawLine(size / 2, pad, size / 2, size - pad);
                        g2.drawLine(pad, size / 2, size - pad, size / 2);
                        break;
                    case EDIT:
                        g2.drawLine(pad + 1, size - pad - 1, size - pad - 2, pad + 2);
                        g2.drawLine(pad + 1, size - pad - 1, pad + 4, size - pad - 1);
                        break;
                    case DELETE:
                        g2.drawLine(pad, pad + 2, size - pad, pad + 2);
                        g2.drawRect(pad + 2, pad + 2, w - 4, h - 2);
                        g2.drawLine(size / 2 - 2, pad, size / 2 + 2, pad);
                        break;
                    case VIEW:
                        g2.drawOval(pad, pad + 2, w, h - 4);
                        g2.fillOval(size / 2 - 2, size / 2 - 2, 4, 4);
                        break;
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
