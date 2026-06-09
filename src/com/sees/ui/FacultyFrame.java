package com.sees.ui;

import com.sees.Main;
import com.sees.data.CSVStore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class FacultyFrame extends JFrame {

    private final String mySubject;
    private DefaultTableModel examTableModel;
    private DefaultTableModel questionTableModel;
    private JComboBox<String> examDropdown;
    private JLabel lblBankEasy, lblBankMedium, lblBankHard;

    public FacultyFrame() {
        super("SEES — Faculty Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mySubject = (Main.currentUser != null && Main.currentUser.subject != null
                && !Main.currentUser.subject.equals("NONE"))
                ? Main.currentUser.subject : "General";

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        String uname = Main.currentUser != null ? Main.currentUser.username : "faculty";
        root.add(Theme.headerBar("Faculty  ·  " + mySubject, uname, "FACULTY"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setFont(Theme.F_LABEL);
        tabs.addTab("  My Exams  ",        buildExamsTab());
        tabs.addTab("  Questions  ",       buildQuestionsTab());
        tabs.addTab("  Student Results  ", buildResultsTab());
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

    // ── Tab 1: My Exams ───────────────────────────────────────────────────────

    private JPanel buildExamsTab() {
        JPanel page = new JPanel(new BorderLayout(24, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));
        page.add(titleBlock("My Exams", "Create and manage exams for " + mySubject), BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);

        // ── LEFT: Create exam card ────────────────────────────────────────────
        JPanel createCard = Theme.card();
        createCard.setLayout(new BoxLayout(createCard, BoxLayout.Y_AXIS));
        createCard.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel ct = cardH("Create New Exam"); ct.setAlignmentX(LEFT_ALIGNMENT);
        JLabel cs = new JLabel("Subject: " + mySubject);
        cs.setFont(Theme.F_SMALL); cs.setForeground(Theme.TEXT_MUTED); cs.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblT = Theme.capsLabel("EXAM TITLE"); lblT.setAlignmentX(LEFT_ALIGNMENT);
        JTextField txtTitle = Theme.styledField();
        txtTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); txtTitle.setAlignmentX(LEFT_ALIGNMENT);

        // Distribution section — white tiles
        JLabel lblDist = new JLabel("Question Distribution  (leave all 0 to use full bank)");
        lblDist.setFont(Theme.F_LABEL); lblDist.setForeground(Theme.TEXT_MUTED); lblDist.setAlignmentX(LEFT_ALIGNMENT);

        JPanel distPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        distPanel.setOpaque(false); distPanel.setAlignmentX(LEFT_ALIGNMENT);
        distPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // White tiles with subtle border
        JSpinner spEasy   = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
        JSpinner spMedium = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
        JSpinner spHard   = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));

        distPanel.add(whiteTile("Easy",   spEasy,   new Color(21, 128, 61)));
        distPanel.add(whiteTile("Medium", spMedium, new Color(161, 98, 7)));
        distPanel.add(whiteTile("Hard",   spHard,   new Color(185, 28, 28)));

        // Total counter
        JLabel lblTotal = new JLabel("Total: 0 questions");
        lblTotal.setFont(Theme.F_LABEL); lblTotal.setForeground(Theme.TEXT_MUTED);
        lblTotal.setAlignmentX(LEFT_ALIGNMENT);

        javax.swing.event.ChangeListener updateTotal = e2 -> {
            int t2 = (int)spEasy.getValue() + (int)spMedium.getValue() + (int)spHard.getValue();
            lblTotal.setText(t2 == 0 ? "Total: all questions (full bank)" : "Total: " + t2 + " questions per student");
            lblTotal.setForeground(t2 == 0 ? Theme.TEXT_MUTED : Theme.ACCENT);
        };
        spEasy.addChangeListener(updateTotal);
        spMedium.addChangeListener(updateTotal);
        spHard.addChangeListener(updateTotal);

        // Duration field
        JLabel lblDur = new JLabel("Time Limit  (0 = no limit)");
        lblDur.setFont(Theme.F_LABEL); lblDur.setForeground(Theme.TEXT_MUTED); lblDur.setAlignmentX(LEFT_ALIGNMENT);

        JPanel durRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        durRow.setOpaque(false); durRow.setAlignmentX(LEFT_ALIGNMENT);
        JSpinner spDuration = new JSpinner(new SpinnerNumberModel(0, 0, 300, 5));
        spDuration.setFont(Theme.F_BODY);
        ((JSpinner.DefaultEditor) spDuration.getEditor()).getTextField().setColumns(4);
        JLabel lblMins = new JLabel("minutes");
        lblMins.setFont(Theme.F_BODY); lblMins.setForeground(Theme.TEXT_MUTED);
        durRow.add(spDuration); durRow.add(lblMins);

        JPanel btnRow = leftFlow();
        JButton btnCreate = Theme.primaryBtn("Create Exam");
        btnCreate.setPreferredSize(new Dimension(160, 44));
        btnRow.add(btnCreate);

        createCard.add(ct); createCard.add(Box.createRigidArea(new Dimension(0, 4)));
        createCard.add(cs); createCard.add(Box.createRigidArea(new Dimension(0, 24)));
        createCard.add(lblT); createCard.add(Box.createRigidArea(new Dimension(0, 6)));
        createCard.add(txtTitle); createCard.add(Box.createRigidArea(new Dimension(0, 24)));
        createCard.add(lblDist); createCard.add(Box.createRigidArea(new Dimension(0, 8)));
        createCard.add(distPanel); createCard.add(Box.createRigidArea(new Dimension(0, 10)));
        createCard.add(lblTotal); createCard.add(Box.createRigidArea(new Dimension(0, 16)));
        createCard.add(lblDur); createCard.add(Box.createRigidArea(new Dimension(0, 6)));
        createCard.add(durRow); createCard.add(Box.createRigidArea(new Dimension(0, 28)));
        createCard.add(btnRow);

        // ── RIGHT: Exam table ─────────────────────────────────────────────────
        JPanel listCard = Theme.card();
        listCard.setLayout(new BorderLayout(0, 12));
        listCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header: title + search
        JPanel listHeader = new JPanel(new BorderLayout(12, 0));
        listHeader.setOpaque(false);
        JLabel listTitle = new JLabel("My Exams  (" + mySubject + ")");
        listTitle.setFont(Theme.F_HEADING); listTitle.setForeground(Theme.TEXT_PRIMARY);

        JTextField txtSearch = Theme.styledField();
        txtSearch.setPreferredSize(new Dimension(180, 34));

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        JLabel srchIcon = new JLabel("⌕  "); srchIcon.setFont(Theme.F_BODY); srchIcon.setForeground(Theme.TEXT_MUTED);
        searchWrap.add(srchIcon, BorderLayout.WEST);
        searchWrap.add(txtSearch, BorderLayout.CENTER);
        listHeader.add(listTitle, BorderLayout.WEST);
        listHeader.add(searchWrap, BorderLayout.EAST);

        // Table — ID, Title, Questions, Status
        examTableModel = new DefaultTableModel(
                new String[]{"Exam ID", "Title", "Questions", "Duration", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable examTable = new JTable(examTableModel);
        styledTable(examTable);

        // Color status column
        examTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel && col == 4) {
                    String status = val != null ? val.toString() : "";
                    if ("Published".equals(status)) {
                        setForeground(new Color(5, 150, 105));
                        setFont(Theme.F_LABEL);
                    } else {
                        setForeground(new Color(161, 98, 7));
                        setFont(Theme.F_LABEL);
                    }
                } else if (!sel) {
                    setForeground(Theme.TEXT_PRIMARY);
                    setFont(Theme.F_BODY);
                }
                return c;
            }
        });

        javax.swing.table.TableRowSorter<DefaultTableModel> examSorter =
            new javax.swing.table.TableRowSorter<>(examTableModel);
        examTable.setRowSorter(examSorter);
        refreshExamTable();

        JScrollPane scroll = new JScrollPane(examTable);
        Theme.styleScrollPane(scroll);

        // Action row
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actRow.setOpaque(false);
        JButton btnPublish  = Theme.primaryBtn("Publish");
        JButton btnDraft    = Theme.secondaryBtn("Set to Draft");
        JButton btnEditSet  = Theme.secondaryBtn("Edit Settings");
        JButton btnDel      = Theme.dangerBtn("Delete");
        btnPublish.setPreferredSize(new Dimension(110, 36));
        btnDraft.setPreferredSize(new Dimension(120, 36));
        btnEditSet.setPreferredSize(new Dimension(130, 36));
        btnDel.setPreferredSize(new Dimension(90, 36));
        actRow.add(btnPublish); actRow.add(btnDraft); actRow.add(btnEditSet); actRow.add(btnDel);

        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(scroll,     BorderLayout.CENTER);
        listCard.add(actRow,     BorderLayout.SOUTH);

        cols.add(createCard); cols.add(listCard);
        page.add(cols, BorderLayout.CENTER);

        // ── Search filter ─────────────────────────────────────────────────────
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e2)  { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e2)  { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e2) { filter(); }
            void filter() {
                String q = txtSearch.getText().trim();
                examSorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
            }
        });

        // ── Create ────────────────────────────────────────────────────────────
        btnCreate.addActionListener(e -> {
            String t = txtTitle.getText().trim();
            if (t.isEmpty()) { warn("Exam title cannot be empty."); return; }

            int easy   = (int) spEasy.getValue();
            int medium = (int) spMedium.getValue();
            int hard   = (int) spHard.getValue();

            int duration = (int) spDuration.getValue();
            String id = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String creator = Main.currentUser != null ? Main.currentUser.username : "faculty";
            // New exams start as Draft (resultsVisible = false)
            CSVStore.appendExam(new CSVStore.Exam(id, t, mySubject, creator, false, easy, medium, hard, duration));

            txtTitle.setText("");
            spEasy.setValue(0); spMedium.setValue(0); spHard.setValue(0);
            spDuration.setValue(0);
            refreshExamTable(); refreshExamDropdown();

            String distInfo = (easy + medium + hard > 0)
                ? "\nDistribution: Easy=" + easy + "  Medium=" + medium + "  Hard=" + hard
                : "\nFull question bank will be used.";
            String durInfo = duration > 0 ? "\nTime limit: " + duration + " minutes" : "\nNo time limit.";
            info("Exam created as Draft!\nExam ID: " + id + distInfo + durInfo + "\n\nPublish it when ready for students.");
        });

        // ── Publish ───────────────────────────────────────────────────────────
        btnPublish.addActionListener(e -> {
            int row = selectedModelRow(examTable);
            if (row < 0) { warn("Select an exam first."); return; }
            String examId = (String) examTableModel.getValueAt(row, 0);
            CSVStore.setExamResultsVisible(examId, true);
            refreshExamTable(); refreshExamDropdown();
            info("Exam published. Students can now take it and view results.");
        });

        // ── Set to Draft ──────────────────────────────────────────────────────
        btnDraft.addActionListener(e -> {
            int row = selectedModelRow(examTable);
            if (row < 0) { warn("Select an exam first."); return; }
            String examId = (String) examTableModel.getValueAt(row, 0);
            CSVStore.setExamResultsVisible(examId, false);
            refreshExamTable(); refreshExamDropdown();
            info("Exam set back to Draft.");
        });

        // ── Edit Settings ─────────────────────────────────────────────────────
        btnEditSet.addActionListener(e -> {
            int row = selectedModelRow(examTable);
            if (row < 0) { warn("Select an exam to edit."); return; }
            String examId2   = (String) examTableModel.getValueAt(row, 0);
            String examTitle2 = (String) examTableModel.getValueAt(row, 1);
            CSVStore.Exam ex = CSVStore.findExam(examId2);
            if (ex == null) { warn("Exam not found."); return; }

            // Build dialog
            JPanel dlg = new JPanel();
            dlg.setLayout(new BoxLayout(dlg, BoxLayout.Y_AXIS));
            dlg.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JLabel dlgTitle = new JLabel("Edit Settings: " + examTitle2);
            dlgTitle.setFont(Theme.F_HEADING); dlgTitle.setForeground(Theme.TEXT_PRIMARY);
            dlgTitle.setAlignmentX(LEFT_ALIGNMENT);

            // Distribution spinners
            JSpinner dlgEasy   = new JSpinner(new SpinnerNumberModel(ex.easyCount,   0, 999, 1));
            JSpinner dlgMedium = new JSpinner(new SpinnerNumberModel(ex.mediumCount, 0, 999, 1));
            JSpinner dlgHard   = new JSpinner(new SpinnerNumberModel(ex.hardCount,   0, 999, 1));
            JSpinner dlgDur    = new JSpinner(new SpinnerNumberModel(ex.durationMinutes, 0, 300, 5));

            JPanel grid = new JPanel(new java.awt.GridLayout(4, 2, 10, 10));
            grid.setAlignmentX(LEFT_ALIGNMENT);
            grid.add(new JLabel("Easy questions:"));   grid.add(dlgEasy);
            grid.add(new JLabel("Medium questions:")); grid.add(dlgMedium);
            grid.add(new JLabel("Hard questions:"));   grid.add(dlgHard);
            grid.add(new JLabel("Duration (mins, 0=unlimited):")); grid.add(dlgDur);

            dlg.add(dlgTitle);
            dlg.add(Box.createRigidArea(new Dimension(0, 16)));
            dlg.add(grid);

            int result = JOptionPane.showConfirmDialog(this, dlg,
                "Edit Exam Settings", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                CSVStore.updateExamSettings(examId2,
                    (int) dlgEasy.getValue(),
                    (int) dlgMedium.getValue(),
                    (int) dlgHard.getValue(),
                    (int) dlgDur.getValue());
                refreshExamTable(); refreshExamDropdown();
                info("Settings updated for \"" + examTitle2 + "\".");
            }
        });

        // ── Delete ────────────────────────────────────────────────────────────
        btnDel.addActionListener(e -> {
            int row = selectedModelRow(examTable);
            if (row < 0) { warn("Select an exam to delete."); return; }
            String examId    = (String) examTableModel.getValueAt(row, 0);
            String examTitle = (String) examTableModel.getValueAt(row, 1);
            if (JOptionPane.showConfirmDialog(this,
                    "Delete \"" + examTitle + "\"?\nThis also removes all its questions and student results.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                    == JOptionPane.YES_OPTION) {
                CSVStore.deleteExam(examId);
                refreshExamTable(); refreshExamDropdown();
                info("Exam deleted.");
            }
        });

        return page;
    }

    /** Returns model row of selected table row, or -1 */
    private int selectedModelRow(JTable t) {
        int viewRow = t.getSelectedRow();
        if (viewRow < 0) return -1;
        return t.convertRowIndexToModel(viewRow);
    }

    /** White tile with colored label for distribution spinners */
    private JPanel whiteTile(String label, JSpinner spinner, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel lbl = new JLabel(label, SwingConstants.LEFT);
        lbl.setFont(Theme.F_CAPS);
        lbl.setForeground(accent);

        spinner.setFont(Theme.F_BODY);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(3);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.LEFT);

        p.add(lbl, BorderLayout.NORTH);
        p.add(spinner, BorderLayout.CENTER);
        return p;
    }

    // ── Tab 2: Questions ──────────────────────────────────────────────────────

    private JPanel buildQuestionsTab() {
        JPanel page = new JPanel(new BorderLayout(24, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("Manage Questions", "Add questions to the bank with difficulty levels"), BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);

        // ── LEFT: Add question form ───────────────────────────────────────────
        JPanel formCard = Theme.card();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel ft = cardH("Add Question"); ft.setAlignmentX(LEFT_ALIGNMENT);

        examDropdown = new JComboBox<>();
        examDropdown.setFont(Theme.F_BODY);
        examDropdown.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        examDropdown.setAlignmentX(LEFT_ALIGNMENT);
        refreshExamDropdown();

        String[] labels = {"QUESTION TEXT", "OPTION A", "OPTION B", "OPTION C", "OPTION D"};
        JTextField[] fields = new JTextField[5];
        for (int i = 0; i < 5; i++) {
            fields[i] = Theme.styledField();
            fields[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            fields[i].setAlignmentX(LEFT_ALIGNMENT);
        }

        JComboBox<String> cbAns  = Theme.styledCombo(new String[]{"A","B","C","D"});
        cbAns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); cbAns.setAlignmentX(LEFT_ALIGNMENT);

        // Difficulty with color badges
        JComboBox<String> cbDiff = new JComboBox<>(new String[]{"EASY", "MEDIUM", "HARD"});
        cbDiff.setFont(Theme.F_BODY);
        cbDiff.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cbDiff.setAlignmentX(LEFT_ALIGNMENT);
        cbDiff.setRenderer(new DifficultyRenderer());

        JPanel btnRow = leftFlow();
        JButton btnAdd = Theme.primaryBtn("Add Question");
        btnRow.add(btnAdd);

        formCard.add(ft); formCard.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel lblEx = Theme.capsLabel("SELECT EXAM"); lblEx.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblEx); formCard.add(Box.createRigidArea(new Dimension(0, 6)));
        formCard.add(examDropdown); formCard.add(Box.createRigidArea(new Dimension(0, 14)));

        for (int i = 0; i < 5; i++) {
            JLabel l = Theme.capsLabel(labels[i]); l.setAlignmentX(LEFT_ALIGNMENT);
            formCard.add(l); formCard.add(Box.createRigidArea(new Dimension(0, 6)));
            formCard.add(fields[i]); formCard.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JLabel lblAns = Theme.capsLabel("CORRECT ANSWER"); lblAns.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblAns); formCard.add(Box.createRigidArea(new Dimension(0, 6)));
        formCard.add(cbAns); formCard.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel lblDiff = Theme.capsLabel("DIFFICULTY"); lblDiff.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblDiff); formCard.add(Box.createRigidArea(new Dimension(0, 6)));
        formCard.add(cbDiff); formCard.add(Box.createRigidArea(new Dimension(0, 20)));
        formCard.add(btnRow);

        // ── RIGHT: Question list + bank counter ───────────────────────────────
        JPanel qListCard = Theme.card();
        qListCard.setLayout(new BorderLayout(0, 10));
        qListCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel qTitle = new JLabel("Questions in Selected Exam");
        qTitle.setFont(Theme.F_HEADING); qTitle.setForeground(Theme.TEXT_PRIMARY);

        // Bank size counter bar
        JPanel bankBar = new JPanel(new GridLayout(1, 3, 8, 0));
        bankBar.setOpaque(false);
        bankBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        lblBankEasy   = bankCountLabel("0 Easy",   new Color(220, 252, 231), new Color(21, 128, 61));
        lblBankMedium = bankCountLabel("0 Medium", new Color(254, 249, 195), new Color(161, 98, 7));
        lblBankHard   = bankCountLabel("0 Hard",   new Color(254, 226, 226), new Color(185, 28, 28));
        bankBar.add(lblBankEasy); bankBar.add(lblBankMedium); bankBar.add(lblBankHard);

        questionTableModel = new DefaultTableModel(
                new String[]{"Q ID", "Question", "Ans", "Difficulty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable qTable = new JTable(questionTableModel);
        styledTable(qTable);
        // Color difficulty column rows
        qTable.setDefaultRenderer(Object.class, new DifficultyTableRenderer());

        JScrollPane qScroll = new JScrollPane(qTable);
        Theme.styleScrollPane(qScroll);

        JPanel qActRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qActRow.setOpaque(false);
        JButton btnRefresh = Theme.secondaryBtn("Refresh");
        JButton btnDelQ    = Theme.dangerBtn("Delete Question");
        btnRefresh.setPreferredSize(new Dimension(100, 36));
        btnDelQ.setPreferredSize(new Dimension(160, 36));
        qActRow.add(btnRefresh); qActRow.add(btnDelQ);

        qListCard.add(qTitle, BorderLayout.NORTH);
        qListCard.add(bankBar, BorderLayout.CENTER);
        JPanel qMain = new JPanel(new BorderLayout());
        qMain.setOpaque(false);
        qMain.add(qScroll, BorderLayout.CENTER);
        qMain.add(qActRow, BorderLayout.SOUTH);
        qListCard.add(qMain, BorderLayout.SOUTH);
        qListCard.setLayout(new BorderLayout(0, 10));
        qListCard.removeAll();
        JPanel qTop = new JPanel(new BorderLayout(0, 8));
        qTop.setOpaque(false);
        qTop.add(qTitle, BorderLayout.NORTH);
        qTop.add(bankBar, BorderLayout.SOUTH);
        qListCard.add(qTop, BorderLayout.NORTH);
        qListCard.add(qScroll, BorderLayout.CENTER);
        qListCard.add(qActRow, BorderLayout.SOUTH);

        cols.add(formCard); cols.add(qListCard);
        page.add(cols, BorderLayout.CENTER);

        examDropdown.addActionListener(e -> refreshQuestionTable());
        btnRefresh.addActionListener(e -> refreshQuestionTable());

        btnAdd.addActionListener(e -> {
            if (examDropdown.getItemCount() == 0) {
                warn("No exams found. Create an exam in 'My Exams' first."); return;
            }
            String eId = selectedExamId();
            String q   = fields[0].getText().trim();
            String a   = fields[1].getText().trim();
            String b   = fields[2].getText().trim();
            String c   = fields[3].getText().trim();
            String d   = fields[4].getText().trim();
            String ans  = (String) cbAns.getSelectedItem();
            String diff = (String) cbDiff.getSelectedItem();
            if (q.isEmpty() || a.isEmpty()) {
                warn("Question text and Option A are required."); return;
            }
            String qId = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            CSVStore.appendQuestion(new CSVStore.Question(qId, eId, q, a, b, c, d, ans, diff));
            for (JTextField f : fields) f.setText("");
            refreshQuestionTable();
            info("Question added!  (ID: " + qId + "  |  Difficulty: " + diff + ")");
        });

        btnDelQ.addActionListener(e -> {
            int row = qTable.getSelectedRow();
            if (row < 0) { warn("Select a question to delete."); return; }
            String qId = (String) questionTableModel.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete this question?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                CSVStore.deleteQuestion(qId);
                refreshQuestionTable();
            }
        });

        return page;
    }

    // ── Tab 3: Student Results ────────────────────────────────────────────────

    private JPanel buildResultsTab() {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("Student Results",
                "Performance data for your exams  (" + mySubject + ")"), BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JTextArea ta = new JTextArea();
        Theme.styleTextArea(ta);

        StringBuilder sb = new StringBuilder();
        List<CSVStore.Exam> myExams = CSVStore.getExamsForSubject(mySubject);
        if (myExams.isEmpty()) {
            sb.append("No exams found for subject: ").append(mySubject);
        } else {
            for (CSVStore.Exam ex : myExams) {
                List<CSVStore.Result> results = CSVStore.getResultsForExam(ex.id);
                sb.append("▌ ").append(ex.title).append("  [").append(ex.id).append("]");
                if (ex.hasDistribution())
                    sb.append("  (E:").append(ex.easyCount).append(" M:").append(ex.mediumCount)
                      .append(" H:").append(ex.hardCount).append(")");
                sb.append("\n");
                if (results.isEmpty()) {
                    sb.append("   No submissions yet.\n");
                } else {
                    sb.append(String.format("   %-20s  %-8s  %-8s  %-10s  %s%n",
                            "STUDENT", "SCORE", "TOTAL", "PERCENT", "RANK"));
                    sb.append("   ").append("─".repeat(56)).append("\n");
                    List<CSVStore.Result> sorted = results.stream()
                        .sorted((a, b) -> b.score - a.score)
                        .collect(java.util.stream.Collectors.toList());
                    for (int i = 0; i < sorted.size(); i++) {
                        CSVStore.Result r = sorted.get(i);
                        int pct = (int) Math.round(r.score * 100.0 / r.total);
                        sb.append(String.format("   %-20s  %-8d  %-8d  %-10s  #%d%n",
                                r.username, r.score, r.total, pct + "%", i + 1));
                    }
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

    // ── Data refresh helpers ──────────────────────────────────────────────────

    private void refreshExamTable() {
        if (examTableModel == null) return;
        examTableModel.setRowCount(0);
        for (CSVStore.Exam e : CSVStore.getExamsForSubject(mySubject)) {
            int total = CSVStore.getQuestions(e.id).size();
            String qStr = total == 0 ? "No questions" : total + " in bank";
            if (e.hasDistribution()) qStr += "  (E:" + e.easyCount + " M:" + e.mediumCount + " H:" + e.hardCount + ")";
            String durStr = e.durationMinutes > 0 ? e.durationMinutes + " min" : "Unlimited";
            examTableModel.addRow(new Object[]{
                e.id, e.title, qStr, durStr,
                e.resultsVisible ? "Published" : "Draft"
            });
        }
    }

    private void refreshExamDropdown() {
        if (examDropdown == null) return;
        examDropdown.removeAllItems();
        for (CSVStore.Exam e : CSVStore.getExamsForSubject(mySubject))
            examDropdown.addItem(e.id + " — " + e.title);
        refreshQuestionTable();
    }

    private void refreshQuestionTable() {
        if (questionTableModel == null || examDropdown == null
                || examDropdown.getItemCount() == 0) return;
        questionTableModel.setRowCount(0);
        String eId = selectedExamId();
        for (CSVStore.Question q : CSVStore.getQuestions(eId)) {
            String shortQ = q.text.length() > 48 ? q.text.substring(0, 45) + "..." : q.text;
            questionTableModel.addRow(new Object[]{q.id, shortQ, q.correctAns, q.difficulty});
        }
        // update bank counters
        if (lblBankEasy != null) {
            lblBankEasy.setText("  " + CSVStore.countByDifficulty(eId, "EASY")   + "  Easy");
            lblBankMedium.setText("  " + CSVStore.countByDifficulty(eId, "MEDIUM") + "  Medium");
            lblBankHard.setText("  " + CSVStore.countByDifficulty(eId, "HARD")   + "  Hard");
        }
    }

    private String selectedExamId() {
        Object item = examDropdown.getSelectedItem();
        if (item == null) return "";
        String entry = item.toString();
        int sep = entry.indexOf(' ');
        return sep > 0 ? entry.substring(0, sep) : entry;
    }

    // ── UI component helpers ──────────────────────────────────────────────────



    /** Label pill showing bank count */
    private JLabel bankCountLabel(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        l.setFont(Theme.F_CAPS); l.setForeground(fg);
        l.setOpaque(false);
        return l;
    }

    /** Color rows in question table by difficulty */
    private static class DifficultyTableRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
            if (!sel) {
                Object diff = t.getModel().getValueAt(row, 3);
                if ("MEDIUM".equals(diff))    c.setBackground(new Color(255, 253, 231));
                else if ("HARD".equals(diff)) c.setBackground(new Color(255, 241, 241));
                else                          c.setBackground(new Color(240, 253, 244));
            }
            return c;
        }
    }

    /** Renderer for difficulty combobox */
    private static class DifficultyRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object val,
                int idx, boolean sel, boolean focus) {
            super.getListCellRendererComponent(list, val, idx, sel, focus);
            if (!sel) {
                if ("MEDIUM".equals(val))    setBackground(new Color(255, 253, 231));
                else if ("HARD".equals(val)) setBackground(new Color(255, 241, 241));
                else                         setBackground(new Color(240, 253, 244));
            }
            return this;
        }
    }

    private void styledTable(JTable t) {
        t.setFont(Theme.F_BODY); t.setRowHeight(36);
        t.setForeground(Theme.TEXT_PRIMARY); t.setBackground(Theme.CARD);
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(Theme.TEXT_PRIMARY);
        t.setGridColor(Theme.BORDER);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.getTableHeader().setFont(Theme.F_CAPS);
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.getTableHeader().setForeground(Theme.TEXT_MUTED);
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

    private JPanel leftFlow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false); p.setAlignmentX(LEFT_ALIGNMENT); return p;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
