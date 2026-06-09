package com.sees.ui;

import com.sees.Main;
import com.sees.data.CSVStore;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class StudentFrame extends JFrame {

    public StudentFrame() {
        super("SEES — Student Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        String uname = Main.currentUser != null ? Main.currentUser.username : "student";
        root.add(Theme.headerBar("Student Dashboard", uname, "STUDENT"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setFont(Theme.F_LABEL);
        tabs.addTab("  Take Exam  ", buildExamPanel());
        tabs.addTab("  My Results  ", buildResultsPanel());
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

    // ── Tab 1: Take Exam ──────────────────────────────────────────────────────

    private JPanel buildExamPanel() {
        JPanel page = new JPanel(new BorderLayout(24, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("Take an Exam", ""),
                BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);

        // LEFT: Enter exam ID
        JPanel enterCard = Theme.card();
        enterCard.setLayout(new BoxLayout(enterCard, BoxLayout.Y_AXIS));
        enterCard.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JLabel et = new JLabel("Start Exam");
        et.setFont(Theme.F_HEADING); et.setForeground(Theme.TEXT_PRIMARY); et.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblId = Theme.capsLabel("EXAM ID"); lblId.setAlignmentX(LEFT_ALIGNMENT);
        JTextField txtExamId = Theme.styledField();
        txtExamId.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); txtExamId.setAlignmentX(LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(LEFT_ALIGNMENT);
        JButton btnStart = Theme.primaryBtn("Start Exam →");
        btnRow.add(btnStart);

        enterCard.add(et); enterCard.add(Box.createRigidArea(new Dimension(0, 28)));
        enterCard.add(lblId); enterCard.add(Box.createRigidArea(new Dimension(0, 6)));
        enterCard.add(txtExamId); enterCard.add(Box.createRigidArea(new Dimension(0, 24)));
        enterCard.add(btnRow);

        // RIGHT: Available exams — clickable table
        JPanel listCard = Theme.card();
        listCard.setLayout(new BorderLayout(0, 12));
        listCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        JLabel listTitle = new JLabel("Available Exams  (Published only)");
        listTitle.setFont(Theme.F_HEADING); listTitle.setForeground(Theme.TEXT_PRIMARY);
        JLabel hint = new JLabel("Click a row to select");
        hint.setFont(Theme.F_SMALL); hint.setForeground(Theme.TEXT_MUTED);
        listHeader.add(listTitle, BorderLayout.WEST);
        listHeader.add(hint, BorderLayout.EAST);

        javax.swing.table.DefaultTableModel examModel =
            new javax.swing.table.DefaultTableModel(new String[]{"Exam ID", "Title", "Subject"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
        for (CSVStore.Exam e : CSVStore.getExams())
            if (e.resultsVisible) // only show Published exams
                examModel.addRow(new Object[]{e.id, e.title, e.subject});

        JTable examTable = new JTable(examModel);
        examTable.setFont(Theme.F_BODY); examTable.setRowHeight(38);
        examTable.setForeground(Theme.TEXT_PRIMARY); examTable.setBackground(Theme.CARD);
        examTable.setSelectionBackground(new Color(219, 234, 254));
        examTable.setSelectionForeground(Theme.TEXT_PRIMARY);
        examTable.setGridColor(Theme.BORDER);
        examTable.setShowHorizontalLines(true); examTable.setShowVerticalLines(false);
        examTable.getTableHeader().setFont(Theme.F_CAPS);
        examTable.getTableHeader().setBackground(new Color(248, 250, 252));
        examTable.getTableHeader().setForeground(Theme.TEXT_MUTED);
        examTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Single click fills the field; double click starts the exam
        examTable.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                int row = examTable.getSelectedRow();
                if (row >= 0) txtExamId.setText((String) examModel.getValueAt(row, 0));
            }
        });
        examTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent ev) {
                if (ev.getClickCount() == 2) btnStart.doClick();
            }
        });

        JScrollPane scroll = new JScrollPane(examTable);
        Theme.styleScrollPane(scroll);
        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(scroll, BorderLayout.CENTER);

        cols.add(enterCard); cols.add(listCard);
        page.add(cols, BorderLayout.CENTER);

        Runnable startExam = () -> {
            String eId = txtExamId.getText().trim().toUpperCase();
            CSVStore.Exam exam = CSVStore.findExam(eId);
            if (exam == null) {
                JOptionPane.showMessageDialog(this, "Invalid Exam ID.",
                        "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<CSVStore.Question> qs = CSVStore.getRandomQuestions(
                    eId, exam.easyCount, exam.mediumCount, exam.hardCount);
            if (qs.isEmpty()) {
                JOptionPane.showMessageDialog(this, "This exam has no questions yet.",
                        "No Questions", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (exam.hasDistribution()) {
                int availEasy   = CSVStore.countByDifficulty(eId, "EASY");
                int availMedium = CSVStore.countByDifficulty(eId, "MEDIUM");
                int availHard   = CSVStore.countByDifficulty(eId, "HARD");
                if (exam.easyCount > availEasy || exam.mediumCount > availMedium || exam.hardCount > availHard) {
                    JOptionPane.showMessageDialog(this,
                        "Warning: Not enough questions in the bank for the set distribution.\nYou will receive fewer questions than expected.",
                        "Partial Bank", JOptionPane.WARNING_MESSAGE);
                }
            }
            String myUser = Main.currentUser.username;
            boolean taken = CSVStore.getResults().stream()
                .anyMatch(r -> r.examId.equals(eId) && r.username.equals(myUser));
            if (taken) {
                JOptionPane.showMessageDialog(this,
                        "You have already completed this exam.\nView your score in the 'My Results' tab.",
                        "Already Attempted", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dispose();
                new ExamActionFrame(eId, qs, exam.durationMinutes).setVisible(true);
            }
        };

        btnStart.addActionListener(e -> startExam.run());
        txtExamId.addActionListener(e -> startExam.run()); // Enter key

        return page;
    }

    // ── Tab 2: My Results ─────────────────────────────────────────────────────

    private JPanel buildResultsPanel() {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(Theme.BG);
        page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
        page.add(titleBlock("My Results", "Your performance across all completed exams"), BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.CARD);

        String myUser = Main.currentUser != null ? Main.currentUser.username : "";
        boolean hasAny = false;

        for (CSVStore.Result r : CSVStore.getResults()) {
            if (!r.username.equals(myUser)) continue;
            hasAny = true;

            CSVStore.Exam exam = CSVStore.findExam(r.examId);
            String examTitle = exam != null ? exam.title : r.examId;
            boolean visible  = exam == null || exam.resultsVisible;

            JPanel row = buildResultRow(r, examTitle, visible, myUser);
            listPanel.add(row);
            listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (!hasAny) {
            JLabel empty = new JLabel("No exams completed yet. Take an exam to see your results here.");
            empty.setFont(Theme.F_BODY); empty.setForeground(Theme.TEXT_MUTED);
            listPanel.add(empty);
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        Theme.styleScrollPane(scroll);
        scroll.getViewport().setBackground(Theme.CARD);
        card.add(scroll, BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildResultRow(CSVStore.Result r, String examTitle, boolean visible, String username) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setBackground(Theme.CARD);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)));

        // Left: exam name + ID
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 4));
        left.setBackground(Theme.CARD);
        JLabel titleLbl = new JLabel(examTitle);
        titleLbl.setFont(Theme.F_HEADING); titleLbl.setForeground(Theme.TEXT_PRIMARY);
        JLabel idLbl = new JLabel("Exam ID: " + r.examId);
        idLbl.setFont(Theme.F_SMALL); idLbl.setForeground(Theme.TEXT_MUTED);
        left.add(titleLbl); left.add(idLbl);

        // Center: stats (or locked message)
        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        center.setBackground(Theme.CARD);

        if (!visible) {
            JLabel locked = new JLabel("🔒  Results not yet released by your instructor");
            locked.setFont(Theme.F_SMALL); locked.setForeground(Theme.TEXT_MUTED);
            center.add(locked);
        } else {
            int pct = (int) Math.round(r.score * 100.0 / r.total);
            // Rank
            List<CSVStore.Result> allForExam = CSVStore.getResultsForExam(r.examId);
            int rank = (int) allForExam.stream().filter(x -> x.score > r.score).count() + 1;
            int total = allForExam.size();

            center.add(statBox(r.score + " / " + r.total, "SCORE"));
            center.add(statBox(pct + "%", "PERCENTAGE"));
            center.add(statBox("#" + rank + " of " + total, "RANK"));
        }

        // Right: review button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setBackground(Theme.CARD);
        if (visible) {
            JButton btnReview = Theme.secondaryBtn("Review Answers");
            btnReview.setPreferredSize(new Dimension(148, 36));
            btnReview.addActionListener(e -> showReview(username, r.examId, examTitle));
            right.add(btnReview);
        }

        row.add(left, BorderLayout.WEST);
        row.add(center, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel statBox(String value, String label) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 3));
        p.setBackground(Theme.CARD);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Helvetica Neue", Font.BOLD, 20));
        val.setForeground(Theme.ACCENT);
        JLabel lbl = Theme.capsLabel(label);
        p.add(val); p.add(lbl);
        return p;
    }

    // ── Answer Review Dialog ──────────────────────────────────────────────────

    private void showReview(String username, String examId, String examTitle) {
        List<CSVStore.Question> questions = CSVStore.getQuestions(examId);
        List<CSVStore.StudentAnswer> myAnswers = CSVStore.getStudentAnswers(username, examId);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        if (questions.isEmpty()) {
            content.add(new JLabel("No questions found for this exam."));
        } else {
            for (int i = 0; i < questions.size(); i++) {
                CSVStore.Question q = questions.get(i);
                final int idx = i;

                String studentAns = myAnswers.stream()
                    .filter(a -> a.questionId.equals(q.id))
                    .map(a -> a.selectedAnswer)
                    .findFirst().orElse("NONE");
                boolean correct = q.correctAns.equals(studentAns);

                JPanel qPanel = new JPanel(new BorderLayout(14, 0));
                qPanel.setBackground(correct ? new Color(240, 253, 244) : new Color(254, 242, 242));
                qPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(correct ? new Color(134, 239, 172) : new Color(252, 165, 165), 1),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
                qPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

                JLabel icon = new JLabel(correct ? "✓" : "✗");
                icon.setFont(new Font("Helvetica Neue", Font.BOLD, 24));
                icon.setForeground(correct ? Theme.SUCCESS : Theme.DANGER);
                icon.setPreferredSize(new Dimension(30, 30));

                JPanel info = new JPanel(new GridLayout(3, 1, 0, 3));
                info.setOpaque(false);

                JLabel qText = new JLabel("<html><b>Q" + (idx+1) + ".</b>  " + q.text + "</html>");
                qText.setFont(Theme.F_BODY); qText.setForeground(Theme.TEXT_PRIMARY);

                JLabel yourAns = new JLabel("Your answer:  " + studentAns
                    + "  —  " + getOptionText(q, studentAns));
                yourAns.setFont(Theme.F_SMALL);
                yourAns.setForeground(correct ? Theme.SUCCESS : Theme.DANGER);

                JLabel correctAns = new JLabel("Correct answer:  " + q.correctAns
                    + "  —  " + getOptionText(q, q.correctAns));
                correctAns.setFont(Theme.F_SMALL);
                correctAns.setForeground(Theme.TEXT_MUTED);

                info.add(qText); info.add(yourAns); info.add(correctAns);

                qPanel.add(icon, BorderLayout.WEST);
                qPanel.add(info, BorderLayout.CENTER);
                content.add(qPanel);
                content.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setPreferredSize(new Dimension(740, 520));
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JOptionPane.showMessageDialog(this, scroll,
                "Answer Review  —  " + examTitle, JOptionPane.PLAIN_MESSAGE);
    }

    private String getOptionText(CSVStore.Question q, String letter) {
        switch (letter) {
            case "A": return q.optA;
            case "B": return q.optB;
            case "C": return q.optC;
            case "D": return q.optD;
            default:  return "Not answered";
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JPanel titleBlock(String title, String sub) {
        JLabel t = Theme.sectionTitle(title);
        JLabel s = new JLabel(sub); s.setFont(Theme.F_BODY); s.setForeground(Theme.TEXT_MUTED);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 3)); p.setOpaque(false);
        p.add(t); p.add(s); return p;
    }
}
