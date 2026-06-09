package com.sees.ui;

import com.sees.Main;
import com.sees.data.CSVStore;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {

    private DefaultTableModel adminTableModel;
    private DefaultTableModel facultyTableModel;
    private DefaultTableModel studentTableModel;

    private TableRowSorter<DefaultTableModel> adminSorter;
    private TableRowSorter<DefaultTableModel> facultySorter;
    private TableRowSorter<DefaultTableModel> studentSorter;

    private JTable adminTable, facultyTable, studentTable;
    private JTabbedPane roleTabs;

    // Stats labels — updated on every refresh
    private JLabel statStudents, statFaculty, statAdmins, statExams, statSubmissions;

    // Edit form fields (right panel)
    private JTextField txtEditUser;
    private JComboBox<String> cbEditRole;
    private JTextField txtEditSubject;
    private JButton btnSaveEdit;
    private boolean editMode = false;

    public AdminFrame() {
        super("SEES — Admin Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        String uname = Main.currentUser != null ? Main.currentUser.username : "admin";
        root.add(Theme.headerBar("Admin Dashboard", uname, "ADMINISTRATOR"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setFont(Theme.F_LABEL);
        tabs.addTab("  User Management  ", buildUsersTab());
        tabs.addTab("  All Results  ",     buildResultsTab());
        tabs.addTab("  Exam Controls  ",   buildExamControlsTab());
        root.add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 12));
        footer.setBackground(Theme.BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        JButton btnLogout = Theme.secondaryBtn("Sign Out");
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        footer.add(btnLogout);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ── Tab 1: User Management ────────────────────────────────────────────────

    private JPanel buildUsersTab() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));

        // ── Stats bar ─────────────────────────────────────────────────────────
        page.add(buildStatsBar(), BorderLayout.NORTH);

        // ── Main content: left form + right table ─────────────────────────────
        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);
        cols.add(buildAddEditCard());
        cols.add(buildUserTableCard());
        page.add(cols, BorderLayout.CENTER);

        return page;
    }

    // ── Stats Bar ─────────────────────────────────────────────────────────────

    private JPanel buildStatsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 5, 12, 0));
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        statStudents    = statTile("Students",    Theme.ACCENT, Theme.CARD);
        statFaculty     = statTile("Faculty",     Theme.ACCENT, Theme.CARD);
        statAdmins      = statTile("Admins",      Theme.ACCENT, Theme.CARD);
        statExams       = statTile("Total Exams", Theme.ACCENT, Theme.CARD);
        statSubmissions = statTile("Submissions", Theme.ACCENT, Theme.CARD);

        bar.add(wrapStat(statStudents,    "Students",    Theme.CARD, Theme.ACCENT));
        bar.add(wrapStat(statFaculty,     "Faculty",     Theme.CARD, Theme.ACCENT));
        bar.add(wrapStat(statAdmins,      "Admins",      Theme.CARD, Theme.ACCENT));
        bar.add(wrapStat(statExams,       "Total Exams", Theme.CARD, Theme.ACCENT));
        bar.add(wrapStat(statSubmissions, "Submissions", Theme.CARD, Theme.ACCENT));

        refreshStats();
        return bar;
    }

    private JLabel statTile(String label, Color accent, Color bg) {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("Helvetica Neue", Font.BOLD, 28));
        l.setForeground(accent);
        return l;
    }

    private JPanel wrapStat(JLabel numLabel, String caption, Color bg, Color accent) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 10, 10);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0, 0, getWidth()-2, getHeight()-2, 10, 10);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel cap = new JLabel(caption, SwingConstants.CENTER);
        cap.setFont(Theme.F_CAPS);
        cap.setForeground(accent);

        p.add(numLabel);
        p.add(cap);
        return p;
    }

    private void refreshStats() {
        List<CSVStore.User> users = CSVStore.getUsers();
        long students = users.stream().filter(u -> "STUDENT".equals(u.role)).count();
        long faculty  = users.stream().filter(u -> "FACULTY".equals(u.role)).count();
        long admins   = users.stream().filter(u -> "ADMIN".equals(u.role)).count();
        long exams    = CSVStore.getExams().size();
        long subs     = CSVStore.getResults().size();

        statStudents.setText(String.valueOf(students));
        statFaculty.setText(String.valueOf(faculty));
        statAdmins.setText(String.valueOf(admins));
        statExams.setText(String.valueOf(exams));
        statSubmissions.setText(String.valueOf(subs));
    }

    // ── Add / Edit Card (LEFT) ────────────────────────────────────────────────

    private JPanel buildAddEditCard() {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel cardTitle = cardH("Add New User"); cardTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblU = Theme.capsLabel("USERNAME"); lblU.setAlignmentX(LEFT_ALIGNMENT);
        JTextField txtUser = Theme.styledField();
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); txtUser.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblP = Theme.capsLabel("PASSWORD  (leave blank when editing)"); lblP.setAlignmentX(LEFT_ALIGNMENT);
        JPasswordField txtPass = Theme.styledPass();
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); txtPass.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblR = Theme.capsLabel("ROLE"); lblR.setAlignmentX(LEFT_ALIGNMENT);
        cbEditRole = Theme.styledCombo(new String[]{"STUDENT", "FACULTY", "ADMIN"});
        cbEditRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); cbEditRole.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblS = Theme.capsLabel("SUBJECT  (required for Faculty)"); lblS.setAlignmentX(LEFT_ALIGNMENT);
        txtEditSubject = Theme.styledField();
        txtEditSubject.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); txtEditSubject.setAlignmentX(LEFT_ALIGNMENT);
        txtEditSubject.setEnabled(false);
        txtEditSubject.setBackground(new Color(241, 245, 249));

        cbEditRole.addItemListener(e -> {
            boolean isFaculty = "FACULTY".equals(cbEditRole.getSelectedItem());
            txtEditSubject.setEnabled(isFaculty);
            txtEditSubject.setBackground(isFaculty ? Color.WHITE : new Color(241, 245, 249));
        });

        // Store refs for edit population
        txtEditUser = txtUser;

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnAdd = Theme.primaryBtn("Add User");
        btnSaveEdit = Theme.primaryBtn("Save Changes");
        btnSaveEdit.setVisible(false);
        JButton btnCancel = Theme.secondaryBtn("Cancel");
        btnCancel.setVisible(false);

        btnRow.add(btnAdd); btnRow.add(btnSaveEdit); btnRow.add(btnCancel);

        card.add(cardTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(lblU); card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtUser); card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(lblP); card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtPass); card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(lblR); card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(cbEditRole); card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(lblS); card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(txtEditSubject); card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(btnRow);

        // ── Add action ────────────────────────────────────────────────────────
        btnAdd.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String p = new String(txtPass.getPassword()).trim();
            String r = (String) cbEditRole.getSelectedItem();
            String s = "FACULTY".equals(r) ? txtEditSubject.getText().trim() : "NONE";
            if (u.isEmpty() || p.isEmpty()) { warn("Username and password cannot be empty."); return; }
            if ("FACULTY".equals(r) && s.isEmpty()) { warn("Subject is required for Faculty."); return; }
            if (CSVStore.getUsers().stream().anyMatch(usr -> usr.username.equals(u))) {
                warn("Username \"" + u + "\" already exists."); return;
            }
            CSVStore.appendUser(new CSVStore.User(u, p, r, s));
            info("User \"" + u + "\" added.");
            clearForm(txtUser, txtPass);
            refreshAll();
            switchToRoleTab(r);
        });

        // ── Save edit action ──────────────────────────────────────────────────
        btnSaveEdit.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String p = new String(txtPass.getPassword()).trim();
            String r = (String) cbEditRole.getSelectedItem();
            String s = "FACULTY".equals(r) ? txtEditSubject.getText().trim() : "NONE";
            if ("FACULTY".equals(r) && s.isEmpty()) { warn("Subject is required for Faculty."); return; }

            // Rewrite user — update role and subject; update password only if provided
            List<CSVStore.User> users = CSVStore.getUsers();
            CSVStore.User existing = users.stream().filter(x -> x.username.equals(u)).findFirst().orElse(null);
            if (existing == null) { warn("User not found."); return; }

            String newPass = p.isEmpty() ? existing.password : p;
            // Delete and re-append with new values
            CSVStore.deleteUser(u);
            CSVStore.appendUser(new CSVStore.User(u, newPass, r, s));

            info("User \"" + u + "\" updated.");
            exitEditMode(cardTitle, btnAdd, btnSaveEdit, btnCancel, txtUser);
            clearForm(txtUser, txtPass);
            refreshAll();
            switchToRoleTab(r);
        });

        // ── Cancel edit ───────────────────────────────────────────────────────
        btnCancel.addActionListener(e -> {
            exitEditMode(cardTitle, btnAdd, btnSaveEdit, btnCancel, txtUser);
            clearForm(txtUser, txtPass);
        });

        // ── Row click → populate edit form ───────────────────────────────────
        // (wired after tables are created in buildUserTableCard)
        // stored as a field action attached during table setup

        return card;
    }

    // ── User Table Card (RIGHT) ───────────────────────────────────────────────

    private JPanel buildUserTableCard() {
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header row: title + search
        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setOpaque(false);
        JLabel tableTitle = new JLabel("Registered Users");
        tableTitle.setFont(Theme.F_HEADING); tableTitle.setForeground(Theme.TEXT_PRIMARY);

        JTextField txtSearch = Theme.styledField();
        txtSearch.setPreferredSize(new Dimension(200, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search...");

        JLabel searchIcon = new JLabel("⌕  ");
        searchIcon.setFont(Theme.F_BODY); searchIcon.setForeground(Theme.TEXT_MUTED);

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        searchWrap.setMaximumSize(new Dimension(220, 36));
        searchWrap.add(searchIcon, BorderLayout.WEST);
        searchWrap.add(txtSearch, BorderLayout.CENTER);

        headerRow.add(tableTitle, BorderLayout.WEST);
        headerRow.add(searchWrap, BorderLayout.EAST);

        // Tables
        adminTableModel   = roleTableModel();
        facultyTableModel = roleTableModel();
        studentTableModel = roleTableModel();

        adminTable   = styledTable(new JTable(adminTableModel));
        facultyTable = styledTable(new JTable(facultyTableModel));
        studentTable = styledTable(new JTable(studentTableModel));

        // Multi-select
        adminTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        facultyTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        studentTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Sorters for search
        adminSorter   = new TableRowSorter<>(adminTableModel);
        facultySorter = new TableRowSorter<>(facultyTableModel);
        studentSorter = new TableRowSorter<>(studentTableModel);
        adminTable.setRowSorter(adminSorter);
        facultyTable.setRowSorter(facultySorter);
        studentTable.setRowSorter(studentSorter);

        refreshUserTable();

        roleTabs = new JTabbedPane();
        roleTabs.setFont(Theme.F_SMALL);
        roleTabs.addTab(" Admins ",   scrollOf(adminTable));
        roleTabs.addTab(" Faculty ",  scrollOf(facultyTable));
        roleTabs.addTab(" Students ", scrollOf(studentTable));

        // Action buttons
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actRow.setOpaque(false);
        JButton btnEdit        = Theme.secondaryBtn("Edit User");
        JButton btnDelete      = Theme.dangerBtn("Delete Selected");
        btnEdit.setPreferredSize(new Dimension(120, 36));
        btnDelete.setPreferredSize(new Dimension(148, 36));
        actRow.add(btnEdit); actRow.add(btnDelete);

        tableCard.add(headerRow,  BorderLayout.NORTH);
        tableCard.add(roleTabs,   BorderLayout.CENTER);
        tableCard.add(actRow,     BorderLayout.SOUTH);

        // ── Search filter ─────────────────────────────────────────────────────
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
            private void applyFilter() {
                String text = txtSearch.getText().trim();
                RowFilter<DefaultTableModel, Object> filter =
                    text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text);
                adminSorter.setRowFilter(filter);
                facultySorter.setRowFilter(filter);
                studentSorter.setRowFilter(filter);
            }
        });

        // ── Edit user ─────────────────────────────────────────────────────────
        btnEdit.addActionListener(e -> {
            JTable active = activeTable();
            int row = active.getSelectedRow();
            if (row < 0) { warn("Select a user to edit."); return; }
            int modelRow = active.convertRowIndexToModel(row);
            DefaultTableModel m = (DefaultTableModel) active.getModel();
            String uname   = (String) m.getValueAt(modelRow, 0);
            String subject = (String) m.getValueAt(modelRow, 1);

            // Find role from CSV
            CSVStore.User u = CSVStore.getUsers().stream()
                .filter(x -> x.username.equals(uname)).findFirst().orElse(null);
            if (u == null) return;

            // Populate form
            txtEditUser.setText(u.username);
            txtEditUser.setEditable(false);
            txtEditUser.setBackground(new Color(241, 245, 249));
            cbEditRole.setSelectedItem(u.role);
            txtEditSubject.setText(u.subject.equals("NONE") ? "" : u.subject);
            boolean isFac = "FACULTY".equals(u.role);
            txtEditSubject.setEnabled(isFac);
            txtEditSubject.setBackground(isFac ? Color.WHITE : new Color(241, 245, 249));

            // Show save/cancel
            Container card = btnEdit.getParent().getParent();
            enterEditMode(uname);
        });

        // ── Bulk / single delete ──────────────────────────────────────────────
        btnDelete.addActionListener(e -> {
            JTable active = activeTable();
            int[] rows = active.getSelectedRows();
            if (rows.length == 0) { warn("Select one or more users to delete."); return; }

            DefaultTableModel m = (DefaultTableModel) active.getModel();
            String[] usernames = new String[rows.length];
            for (int i = 0; i < rows.length; i++)
                usernames[i] = (String) m.getValueAt(active.convertRowIndexToModel(rows[i]), 0);

            // Check self-delete
            String me = Main.currentUser != null ? Main.currentUser.username : "";
            for (String u : usernames)
                if (u.equals(me)) { warn("You cannot delete your own account."); return; }

            String msg = rows.length == 1
                ? "Delete user \"" + usernames[0] + "\"? This cannot be undone."
                : "Delete " + rows.length + " selected users? This cannot be undone.";

            if (JOptionPane.showConfirmDialog(this, msg, "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                    == JOptionPane.YES_OPTION) {
                for (String u : usernames) CSVStore.deleteUser(u);
                refreshAll();
                info(rows.length == 1 ? "User deleted." : rows.length + " users deleted.");
            }
        });

        return tableCard;
    }

    // ── Edit mode helpers ─────────────────────────────────────────────────────

    private void enterEditMode(String username) {
        editMode = true;
        // Find and update the card title and button visibility
        // Walk up to find the card panel
        SwingUtilities.invokeLater(() -> {
            Container card = txtEditUser.getParent();
            while (card != null && !(card instanceof JPanel && ((JPanel)card).getBorder() != null
                    && card.getLayout() instanceof BoxLayout)) {
                card = card.getParent();
            }
            if (card != null) {
                for (Component c : card.getComponents()) {
                    if (c instanceof JLabel && ((JLabel)c).getFont().equals(Theme.F_HEADING)) {
                        ((JLabel)c).setText("Edit User: " + username);
                    }
                }
            }
            btnSaveEdit.setVisible(true);
            // Find cancel and add buttons
            Container btnParent = btnSaveEdit.getParent();
            if (btnParent != null) {
                for (Component c : btnParent.getComponents()) {
                    if (c instanceof JButton) {
                        JButton b = (JButton) c;
                        if (b.getText().equals("Add User")) b.setVisible(false);
                        if (b.getText().equals("Cancel"))   b.setVisible(true);
                    }
                }
            }
        });
    }

    private void exitEditMode(JLabel title, JButton btnAdd, JButton btnSave, JButton btnCancel, JTextField txtUser) {
        editMode = false;
        title.setText("Add New User");
        btnAdd.setVisible(true);
        btnSave.setVisible(false);
        btnCancel.setVisible(false);
        txtUser.setEditable(true);
        txtUser.setBackground(Color.WHITE);
    }

    // ── Other tabs ────────────────────────────────────────────────────────────

    private JPanel buildResultsTab() {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("All Exam Results", "Complete results across all students and exams"), BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JTextArea ta = new JTextArea();
        Theme.styleTextArea(ta);

        StringBuilder sb = new StringBuilder();
        List<CSVStore.Exam> exams = CSVStore.getExams();
        if (exams.isEmpty()) {
            sb.append("No exams created yet.");
        } else {
            for (CSVStore.Exam ex : exams) {
                List<CSVStore.Result> results = CSVStore.getResultsForExam(ex.id);
                sb.append("▌ ").append(ex.title).append("  [").append(ex.id).append("]")
                  .append("  Subject: ").append(ex.subject)
                  .append("  Results: ").append(ex.resultsVisible ? "Visible" : "Hidden").append("\n");
                if (results.isEmpty()) {
                    sb.append("   No submissions yet.\n");
                } else {
                    sb.append(String.format("   %-20s  %-8s  %-8s  %s%n", "STUDENT", "SCORE", "TOTAL", "PERCENT"));
                    sb.append("   ").append("─".repeat(50)).append("\n");
                    results.stream().sorted((a, b) -> b.score - a.score).forEach(r -> {
                        int pct = (int) Math.round(r.score * 100.0 / r.total);
                        sb.append(String.format("   %-20s  %-8d  %-8d  %d%%%n", r.username, r.score, r.total, pct));
                    });
                }
                sb.append("\n");
            }
        }
        ta.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(ta);
        Theme.styleScrollPane(scroll);
        card.add(scroll, BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildExamControlsTab() {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("Exam Controls", "Toggle whether students can view their results after submitting"),
                BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.CARD);

        List<CSVStore.Exam> exams = CSVStore.getExams();
        if (exams.isEmpty()) {
            JLabel empty = new JLabel("No exams created yet.");
            empty.setFont(Theme.F_BODY); empty.setForeground(Theme.TEXT_MUTED);
            listPanel.add(empty);
        } else {
            for (CSVStore.Exam ex : exams) {
                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setBackground(Theme.CARD);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
                row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

                JPanel info = new JPanel(new GridLayout(2, 1, 0, 3));
                info.setBackground(Theme.CARD);
                JLabel nameLabel = new JLabel(ex.title + "  [" + ex.id + "]");
                nameLabel.setFont(Theme.F_BODY); nameLabel.setForeground(Theme.TEXT_PRIMARY);
                JLabel subLabel  = new JLabel("Subject: " + ex.subject + "  ·  Created by: " + ex.createdBy);
                subLabel.setFont(Theme.F_SMALL); subLabel.setForeground(Theme.TEXT_MUTED);
                info.add(nameLabel); info.add(subLabel);

                JToggleButton toggle = new JToggleButton(ex.resultsVisible ? "Results Visible" : "Results Hidden");
                toggle.setSelected(ex.resultsVisible);
                toggle.setFont(Theme.F_SMALL);
                toggle.setFocusPainted(false);
                toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                applyToggleStyle(toggle, ex.resultsVisible);
                toggle.setPreferredSize(new Dimension(168, 34));
                toggle.addActionListener(ev -> {
                    boolean v = toggle.isSelected();
                    CSVStore.setExamResultsVisible(ex.id, v);
                    toggle.setText(v ? "Results Visible" : "Results Hidden");
                    applyToggleStyle(toggle, v);
                });

                row.add(Theme.padded(info, 10, 0, 10, 0), BorderLayout.CENTER);
                row.add(toggle, BorderLayout.EAST);
                listPanel.add(row);
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        Theme.styleScrollPane(scroll);
        scroll.getViewport().setBackground(Theme.CARD);
        card.add(scroll, BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // ── Data refresh ──────────────────────────────────────────────────────────

    private void refreshUserTable() {
        adminTableModel.setRowCount(0);
        facultyTableModel.setRowCount(0);
        studentTableModel.setRowCount(0);
        for (CSVStore.User u : CSVStore.getUsers()) {
            Object[] row = new Object[]{u.username, u.subject};
            if ("ADMIN".equals(u.role))        adminTableModel.addRow(row);
            else if ("FACULTY".equals(u.role)) facultyTableModel.addRow(row);
            else                               studentTableModel.addRow(row);
        }
    }

    private void refreshAll() {
        refreshUserTable();
        refreshStats();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void switchToRoleTab(String role) {
        if (roleTabs == null) return;
        if ("ADMIN".equals(role))        roleTabs.setSelectedIndex(0);
        else if ("FACULTY".equals(role)) roleTabs.setSelectedIndex(1);
        else                             roleTabs.setSelectedIndex(2);
    }

    private JTable activeTable() {
        if (roleTabs == null) return adminTable;
        int i = roleTabs.getSelectedIndex();
        return i == 0 ? adminTable : i == 1 ? facultyTable : studentTable;
    }

    private DefaultTableModel roleTableModel() {
        return new DefaultTableModel(new String[]{"Username", "Subject"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable styledTable(JTable t) {
        t.setFont(Theme.F_BODY); t.setRowHeight(36);
        t.setForeground(Theme.TEXT_PRIMARY); t.setBackground(Theme.CARD);
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(Theme.TEXT_PRIMARY);
        t.setGridColor(Theme.BORDER);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.getTableHeader().setFont(Theme.F_CAPS);
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.getTableHeader().setForeground(Theme.TEXT_MUTED);
        return t;
    }

    private JScrollPane scrollOf(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        Theme.styleScrollPane(sp);
        return sp;
    }

    private JPanel titleBlock(String title, String sub) {
        JLabel t = Theme.sectionTitle(title);
        JLabel s = new JLabel(sub); s.setFont(Theme.F_BODY); s.setForeground(Theme.TEXT_MUTED);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 3)); p.setOpaque(false);
        p.add(t); p.add(s); return p;
    }

    private JLabel cardH(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_HEADING); l.setForeground(Theme.TEXT_PRIMARY);
        l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }

    private void clearForm(JTextField txtUser, JPasswordField txtPass) {
        txtUser.setText(""); txtPass.setText("");
        txtEditSubject.setText("");
        txtUser.setEditable(true);
        txtUser.setBackground(Color.WHITE);
    }

    private void applyToggleStyle(JToggleButton t, boolean visible) {
        t.setBackground(visible ? new Color(209, 250, 229) : new Color(254, 226, 226));
        t.setForeground(visible ? new Color(5, 150, 105) : Theme.DANGER);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
