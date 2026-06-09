package com.sees.ui;

import com.sees.Main;
import com.sees.data.CSVStore;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        super("Smart Examination and Evaluation System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // ── Left Brand Panel ──────────────────────────────────────────────────
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Accent left stripe
                g2.setColor(Theme.ACCENT);
                g2.fillRect(0, 0, 4, getHeight());
                // Subtle grid texture
                g2.setColor(new Color(255, 255, 255, 6));
                for (int x = 0; x < getWidth(); x += 40) {
                    g2.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += 40) {
                    g2.drawLine(0, y, getWidth(), y);
                }
                g2.dispose();
            }
        };
        left.setPreferredSize(new Dimension(460, 0));
        left.setOpaque(false);

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 48, 0, 48));

        JLabel name = new JLabel("<html>Smart Examination<br>&amp; Evaluation System</html>");
        name.setFont(new Font("Helvetica Neue", Font.PLAIN, 20));
        name.setForeground(new Color(148, 163, 184));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Accent divider
        JPanel accentLine = new JPanel();
        accentLine.setBackground(Theme.ACCENT);
        accentLine.setMaximumSize(new Dimension(56, 3));
        accentLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html>Conduct exams. Track results.<br>Manage users. All in one place.</html>");
        tagline.setFont(new Font("Helvetica Neue", Font.PLAIN, 13));
        tagline.setForeground(new Color(71, 85, 105));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(name);
        brand.add(Box.createRigidArea(new Dimension(0, 28)));
        brand.add(accentLine);
        brand.add(Box.createRigidArea(new Dimension(0, 28)));
        brand.add(tagline);
        left.add(brand);

        // ── Right Login Panel ─────────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.BG);

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
        card.setPreferredSize(new Dimension(420, 400));

        JLabel lblHead = new JLabel("Welcome back");
        lblHead.setFont(new Font("Helvetica Neue", Font.BOLD, 28));
        lblHead.setForeground(Theme.TEXT_PRIMARY);
        lblHead.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Sign in to your account to continue");
        lblSub.setFont(Theme.F_BODY);
        lblSub.setForeground(Theme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblU = Theme.capsLabel("USERNAME");
        lblU.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField txtUser = Theme.styledField();
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblP = Theme.capsLabel("PASSWORD");
        lblP.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField txtPass = Theme.styledPass();
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btns = new JPanel(new GridLayout(1, 2, 12, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnLogin = Theme.primaryBtn("Sign In");
        JButton btnExit  = Theme.secondaryBtn("Exit");
        btns.add(btnLogin);
        btns.add(btnExit);

        card.add(lblHead);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(lblSub);
        card.add(Box.createRigidArea(new Dimension(0, 36)));
        card.add(lblU);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtUser);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(lblP);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtPass);
        card.add(Box.createRigidArea(new Dimension(0, 32)));
        card.add(btns);

        right.add(card);
        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);

        // ── Actions ───────────────────────────────────────────────────────────
        Runnable doLogin = () -> {
            String u = txtUser.getText().trim();
            String p = new String(txtPass.getPassword());
            for (CSVStore.User user : CSVStore.getUsers()) {
                if (user.username.equals(u) && user.password.equals(p)) {
                    Main.currentUser = user;
                    dispose();
                    if (user.role.equals("ADMIN"))   new AdminFrame().setVisible(true);
                    else if (user.role.equals("FACULTY")) new FacultyFrame().setVisible(true);
                    else if (user.role.equals("STUDENT")) new StudentFrame().setVisible(true);
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        };

        btnLogin.addActionListener(e -> doLogin.run());
        txtPass.addActionListener(e -> doLogin.run());
        btnExit.addActionListener(e -> System.exit(0));
    }
}
