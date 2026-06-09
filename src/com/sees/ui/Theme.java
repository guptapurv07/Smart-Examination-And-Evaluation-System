package com.sees.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Theme {
    // Color Palette - Professional Navy/Slate Corporate
    public static final Color NAVY         = new Color(15, 32, 68);
    public static final Color NAVY_LIGHT   = new Color(26, 54, 93);
    public static final Color ACCENT       = new Color(37, 99, 235);
    public static final Color ACCENT_DARK  = new Color(29, 78, 216);
    public static final Color BG           = new Color(241, 245, 249);
    public static final Color CARD         = new Color(255, 255, 255);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED   = new Color(100, 116, 139);
    public static final Color BORDER       = new Color(226, 232, 240);
    public static final Color SUCCESS      = new Color(5, 150, 105);
    public static final Color DANGER       = new Color(220, 38, 38);
    public static final Color SIDEBAR_TEXT = new Color(148, 163, 184);
    public static final Color ROW_EVEN     = new Color(248, 250, 252);

    // Typography - Helvetica Neue (available on macOS)
    public static Font font(int style, int size) {
        return new Font("Helvetica Neue", style, size);
    }

    public static final Font F_DISPLAY  = font(Font.BOLD,  32);
    public static final Font F_TITLE    = font(Font.BOLD,  20);
    public static final Font F_HEADING  = font(Font.BOLD,  16);
    public static final Font F_LABEL    = font(Font.BOLD,  12);
    public static final Font F_BODY     = font(Font.PLAIN, 14);
    public static final Font F_SMALL    = font(Font.PLAIN, 12);
    public static final Font F_CAPS     = font(Font.BOLD,  11);
    public static final Font F_MONO     = new Font("Menlo", Font.PLAIN, 13);
    public static final Font F_BTN      = font(Font.BOLD,  13);

    // ── Styled Components ──────────────────────────────────────────────────────

    public static JButton primaryBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() || getModel().isPressed() ? ACCENT_DARK : ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(F_BTN);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        styleBtn(btn);
        return btn;
    }

    public static JButton secondaryBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(241,245,249) : CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(F_BTN);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        styleBtn(btn);
        return btn;
    }

    public static JButton dangerBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(185,28,28) : DANGER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(F_BTN);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        styleBtn(btn);
        return btn;
    }

    private static void styleBtn(JButton btn) {
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JTextField styledField() {
        JTextField tf = new JTextField() {
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hasFocus() ? ACCENT : BORDER);
                g2.setStroke(new BasicStroke(hasFocus() ? 2f : 1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        tf.setFont(F_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(CARD);
        tf.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        tf.setPreferredSize(new Dimension(300, 42));
        return tf;
    }

    public static JPasswordField styledPass() {
        JPasswordField pf = new JPasswordField() {
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hasFocus() ? ACCENT : BORDER);
                g2.setStroke(new BasicStroke(hasFocus() ? 2f : 1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        pf.setFont(F_BODY);
        pf.setForeground(TEXT_PRIMARY);
        pf.setBackground(CARD);
        pf.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        pf.setPreferredSize(new Dimension(300, 42));
        return pf;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(F_BODY);
        cb.setBackground(CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setPreferredSize(new Dimension(300, 42));
        return cb;
    }

    public static JLabel capsLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(F_CAPS);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    // ── Layout Helpers ─────────────────────────────────────────────────────────

    /** White card panel with shadow-like border and rounded feel */
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // shadow
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth()-3, getHeight()-3, 12, 12);
                // card
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth()-3, getHeight()-3, 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    /** Full-width navy top header bar */
    public static JPanel headerBar(String title, String user, String role) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(ACCENT);
                g2.fillRect(0, getHeight()-3, getWidth(), 3);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 64));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 32, 0, 32));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(F_HEADING);
        lblTitle.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        JLabel lblUser = new JLabel(user + "  ·  " + role);
        lblUser.setFont(F_SMALL);
        lblUser.setForeground(SIDEBAR_TEXT);
        right.add(lblUser);

        bar.add(lblTitle, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Section title label */
    public static JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(F_TITLE);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /** Thin horizontal divider */
    public static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    /** Style a JTextArea to look clean */
    public static void styleTextArea(JTextArea ta) {
        ta.setFont(F_MONO);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(CARD);
        ta.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        ta.setEditable(false);
    }

    /** Style a JScrollPane */
    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(CARD);
    }

    /** Padding panel wrapping content */
    public static JPanel padded(JComponent content, int top, int left, int bottom, int right) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
        p.add(content);
        return p;
    }
}
