package com.sees.ui;

import com.sees.Main;
import com.sees.data.CSVStore;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class ExamActionFrame extends JFrame {

    // ── Exam data ─────────────────────────────────────────────────────────────
    private final String examId;
    private final List<CSVStore.Question> questions;
    private final String[] userAnswers;
    private int currentIndex = 0;

    // ── Timer engine ──────────────────────────────────────────────────────────
    // Source of truth: wall-clock start time + fixed end time.
    // Navigation, repaints, GC pauses — nothing can drift the remaining time.
    private final long endTimeNanos;       // System.nanoTime() at which exam ends (0 = no limit)
    private final boolean hasTimer;
    private javax.swing.Timer swingTimer;  // fires every 500 ms just to refresh the UI label
    private volatile boolean submitted = false; // guard against double-submit

    // ── UI components ─────────────────────────────────────────────────────────
    private JLabel lblCounter;
    private JLabel lblTimer;
    private JLabel lblProgress;
    private JLabel lblQuestion;
    private JRadioButton rbA, rbB, rbC, rbD;
    private ButtonGroup bg;
    private JButton btnPrev, btnNext, btnSubmit;

    public ExamActionFrame(String examId, List<CSVStore.Question> qs, int durationMinutes) {
        super("SEES — Exam in Progress");
        this.examId    = examId;
        this.questions = qs;
        this.userAnswers = new String[qs.size()];
        this.hasTimer  = durationMinutes > 0;
        // Record the absolute end time immediately — before any UI work
        this.endTimeNanos = hasTimer
            ? System.nanoTime() + (long) durationMinutes * 60L * 1_000_000_000L
            : 0L;

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Block window close — student must submit
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                int ans = JOptionPane.showConfirmDialog(ExamActionFrame.this,
                    "You cannot close the exam window.\nWould you like to submit your exam now?",
                    "Exam in Progress", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (ans == JOptionPane.YES_OPTION) triggerSubmit();
            }
        });

        buildUI();
        loadQuestion();

        if (hasTimer) startTimer();
    }

    // ── UI construction ───────────────────────────────────────────────────────

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.ACCENT);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(0, 64));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 36, 0, 36));

        lblCounter = new JLabel("Question 1 of " + questions.size());
        lblCounter.setFont(Theme.F_HEADING);
        lblCounter.setForeground(Color.WHITE);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        topRight.setOpaque(false);

        lblProgress = new JLabel("0 / " + questions.size() + " answered");
        lblProgress.setFont(Theme.F_SMALL);
        lblProgress.setForeground(Theme.SIDEBAR_TEXT);

        lblTimer = new JLabel(hasTimer ? "-- : --" : "No time limit");
        lblTimer.setFont(new Font("Helvetica Neue", Font.BOLD, 18));
        lblTimer.setForeground(hasTimer ? Color.WHITE : Theme.SIDEBAR_TEXT);

        topRight.add(lblProgress);
        topRight.add(lblTimer);

        topBar.add(lblCounter, BorderLayout.CENTER);
        topBar.add(topRight, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Question card ─────────────────────────────────────────────────────
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Theme.BG);

        JPanel questionCard = Theme.card();
        questionCard.setLayout(new BoxLayout(questionCard, BoxLayout.Y_AXIS));
        questionCard.setBorder(BorderFactory.createEmptyBorder(48, 56, 48, 56));
        questionCard.setPreferredSize(new Dimension(860, 500));
        questionCard.setMaximumSize(new Dimension(860, 500));

        lblQuestion = new JLabel();
        lblQuestion.setFont(new Font("Helvetica Neue", Font.BOLD, 20));
        lblQuestion.setForeground(Theme.TEXT_PRIMARY);
        lblQuestion.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = Theme.divider();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        rbA = styledRadio(); rbB = styledRadio();
        rbC = styledRadio(); rbD = styledRadio();
        bg  = new ButtonGroup();
        bg.add(rbA); bg.add(rbB); bg.add(rbC); bg.add(rbD);

        questionCard.add(lblQuestion);
        questionCard.add(Box.createRigidArea(new Dimension(0, 28)));
        questionCard.add(sep);
        questionCard.add(Box.createRigidArea(new Dimension(0, 28)));
        questionCard.add(rbA); questionCard.add(Box.createRigidArea(new Dimension(0, 16)));
        questionCard.add(rbB); questionCard.add(Box.createRigidArea(new Dimension(0, 16)));
        questionCard.add(rbC); questionCard.add(Box.createRigidArea(new Dimension(0, 16)));
        questionCard.add(rbD);

        content.add(questionCard);
        root.add(content, BorderLayout.CENTER);

        // ── Bottom navigation ─────────────────────────────────────────────────
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(Theme.CARD);
        navBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        JPanel navInner = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
        navInner.setBackground(Theme.CARD);

        btnPrev   = Theme.secondaryBtn("← Previous");
        btnNext   = Theme.secondaryBtn("Next →");
        btnSubmit = Theme.dangerBtn("Submit Exam");

        btnPrev.setPreferredSize(new Dimension(140, 40));
        btnNext.setPreferredSize(new Dimension(140, 40));
        btnSubmit.setPreferredSize(new Dimension(160, 40));

        navInner.add(btnPrev);
        navInner.add(btnNext);
        navInner.add(Box.createRigidArea(new Dimension(20, 0)));
        navInner.add(btnSubmit);
        navBar.add(navInner, BorderLayout.CENTER);
        root.add(navBar, BorderLayout.SOUTH);

        setContentPane(root);

        // ── Navigation actions ────────────────────────────────────────────────
        btnPrev.addActionListener(e -> {
            saveAnswer();
            if (currentIndex > 0) { currentIndex--; loadQuestion(); }
        });
        btnNext.addActionListener(e -> {
            saveAnswer();
            if (currentIndex < questions.size() - 1) { currentIndex++; loadQuestion(); }
        });
        btnSubmit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Submit exam? You won't be able to change your answers.",
                "Confirm Submission", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) triggerSubmit();
        });
    }

    // ── Timer engine ──────────────────────────────────────────────────────────

    private void startTimer() {
        // Fire every 500ms — only to update the display label.
        // Remaining time is ALWAYS computed from wall clock, never accumulated.
        swingTimer = new javax.swing.Timer(500, e -> tickTimer());
        swingTimer.setInitialDelay(0);
        swingTimer.start();
    }

    private void tickTimer() {
        if (submitted) { swingTimer.stop(); return; }

        long remainingNanos = endTimeNanos - System.nanoTime();

        if (remainingNanos <= 0) {
            // Time's up
            swingTimer.stop();
            lblTimer.setText("00:00");
            lblTimer.setForeground(Theme.DANGER);
            triggerSubmit();
            return;
        }

        long totalSeconds = remainingNanos / 1_000_000_000L;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        String display = String.format("%02d:%02d", minutes, seconds);
        lblTimer.setText(display);

        // Warning colours
        if (totalSeconds <= 60) {
            lblTimer.setForeground(Theme.DANGER);
            // Pulse: alternate bold and plain every second
            lblTimer.setFont(new Font("Helvetica Neue",
                (totalSeconds % 2 == 0) ? Font.BOLD : Font.PLAIN, 20));
        } else if (totalSeconds <= 300) {
            lblTimer.setForeground(new Color(217, 119, 6)); // amber at 5 min
        } else {
            lblTimer.setForeground(Color.WHITE);
        }
    }

    // ── Submit (thread-safe, idempotent) ──────────────────────────────────────

    private synchronized void triggerSubmit() {
        if (submitted) return; // already submitted — ignore any further calls
        submitted = true;
        if (swingTimer != null) swingTimer.stop();
        saveAnswer();

        // Run on EDT to be safe
        SwingUtilities.invokeLater(this::evaluate);
    }

    // ── Question helpers ──────────────────────────────────────────────────────

    private void saveAnswer() {
        if (rbA.isSelected())      userAnswers[currentIndex] = "A";
        else if (rbB.isSelected()) userAnswers[currentIndex] = "B";
        else if (rbC.isSelected()) userAnswers[currentIndex] = "C";
        else if (rbD.isSelected()) userAnswers[currentIndex] = "D";
        updateProgress();
    }

    private void updateProgress() {
        int answered = 0;
        for (String a : userAnswers) if (a != null) answered++;
        lblProgress.setText(answered + " / " + questions.size() + " answered");
    }

    private void loadQuestion() {
        bg.clearSelection();
        CSVStore.Question q = questions.get(currentIndex);

        lblCounter.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        lblQuestion.setText("<html><body style='width:720px'>"
                + "Q" + (currentIndex + 1) + ".  " + q.text + "</body></html>");

        rbA.setText("  A   " + q.optA);
        rbB.setText("  B   " + q.optB);
        rbC.setText("  C   " + q.optC);
        rbD.setText("  D   " + q.optD);

        String prev = userAnswers[currentIndex];
        if ("A".equals(prev))      rbA.setSelected(true);
        else if ("B".equals(prev)) rbB.setSelected(true);
        else if ("C".equals(prev)) rbC.setSelected(true);
        else if ("D".equals(prev)) rbD.setSelected(true);

        btnPrev.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < questions.size() - 1);
        updateProgress();
    }

    private JRadioButton styledRadio() {
        JRadioButton rb = new JRadioButton();
        rb.setFont(new Font("Helvetica Neue", Font.PLAIN, 16));
        rb.setForeground(Theme.TEXT_PRIMARY);
        rb.setBackground(Theme.CARD);
        rb.setOpaque(false);
        rb.setAlignmentX(Component.LEFT_ALIGNMENT);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return rb;
    }

    // ── Evaluation ────────────────────────────────────────────────────────────

    private void evaluate() {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            CSVStore.Question q = questions.get(i);
            String sel = userAnswers[i] == null ? "NONE" : userAnswers[i];
            boolean correct = q.correctAns.equals(sel);
            if (correct) score++;
            CSVStore.appendStudentAnswer(
                new CSVStore.StudentAnswer(Main.currentUser.username, examId, q.id, sel, correct));
        }
        CSVStore.appendResult(
            new CSVStore.Result(Main.currentUser.username, examId, score, questions.size()));

        int pct = (int) Math.round(score * 100.0 / questions.size());
        JOptionPane.showMessageDialog(this,
            "Exam submitted!\n\nScore: " + score + " / " + questions.size() + "  (" + pct + "%)",
            "Exam Complete", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        new StudentFrame().setVisible(true);
    }
}
