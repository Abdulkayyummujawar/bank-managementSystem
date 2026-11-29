package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * UiTheme (shared look and feel).
 *
 * Keeps every colour, font and small component style in one place so the
 * three screens of the application look consistent.
 */
public final class UiTheme {

    public static final Color PRIMARY = new Color(0x1E3A5F);
    public static final Color ACCENT = new Color(0x2E86DE);
    public static final Color SUCCESS = new Color(0x1E8449);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color NEUTRAL = new Color(0x7F8C8D);
    public static final Color BACKGROUND = new Color(0xF4F6F8);
    public static final Color BORDER = new Color(0xDDE4EA);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HEADING = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font LABEL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FIELD = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BOLD_LABEL = new Font("Segoe UI", Font.BOLD, 13);

    private UiTheme() {
        // utility class - never instantiated
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL);
        label.setForeground(new Color(0x2C3E50));
        return label;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FIELD);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    public static JButton button(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * A white card that holds a form, used on every screen.
     */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return panel;
    }
}
