package com.sees.data;

import java.io.*;
import java.util.*;
import java.util.stream.*;

public class CSVStore {
    private static final String DIR       = "data";
    private static final String USERS     = DIR + "/users.csv";
    private static final String EXAMS     = DIR + "/exams.csv";
    private static final String QUESTIONS = DIR + "/questions.csv";
    private static final String RESULTS   = DIR + "/results.csv";
    private static final String ANSWERS   = DIR + "/student_answers.csv";

    // ── Model Classes ─────────────────────────────────────────────────────────

    public static class User {
        public String username, password, role, subject;
        public User(String u, String p, String r, String s) {
            username = u; password = p; role = r;
            subject = (s == null || s.isEmpty()) ? "NONE" : s;
        }
        public String toCSV() {
            return sanitize(username)+","+sanitize(password)+","+role+","+sanitize(subject);
        }
    }

    /**
     * Exam CSV format (v3):
     * id, title, subject, createdBy, resultsVisible, easyCount, mediumCount, hardCount, durationMinutes
     *
     * durationMinutes = 0 means no time limit (unlimited).
     */
    public static class Exam {
        public String id, title, subject, createdBy;
        public boolean resultsVisible;
        public int easyCount, mediumCount, hardCount;
        public int durationMinutes; // 0 = unlimited

        public Exam(String i, String t, String s, String cb, boolean rv,
                    int easy, int med, int hard, int duration) {
            id = i; title = t;
            subject   = (s  == null || s.isEmpty())  ? "GENERAL" : s;
            createdBy = (cb == null || cb.isEmpty()) ? "SYSTEM"  : cb;
            resultsVisible = rv;
            easyCount = easy; mediumCount = med; hardCount = hard;
            durationMinutes = Math.max(0, duration);
        }

        /** Total questions that will be served to each student */
        public int totalQuestions() { return easyCount + mediumCount + hardCount; }

        /** Is the question-bank / distribution feature active for this exam? */
        public boolean hasDistribution() {
            return easyCount > 0 || mediumCount > 0 || hardCount > 0;
        }

        /** Does this exam have a time limit? */
        public boolean hasTimer() { return durationMinutes > 0; }

        public String toCSV() {
            return id+","+sanitize(title)+","+sanitize(subject)+","+sanitize(createdBy)
                  +","+resultsVisible+","+easyCount+","+mediumCount+","+hardCount
                  +","+durationMinutes;
        }
    }

    /**
     * Question CSV format:
     * id, examId, text, optA, optB, optC, optD, correctAns, difficulty
     *
     * difficulty = EASY | MEDIUM | HARD  (defaults to EASY for old rows)
     */
    public static class Question {
        public String id, examId, text, optA, optB, optC, optD, correctAns, difficulty;

        public Question(String id, String eId, String t,
                        String a, String b, String c, String d,
                        String correct, String diff) {
            this.id = id; examId = eId; text = t;
            optA = a; optB = b; optC = c; optD = d;
            correctAns = correct;
            difficulty = (diff == null || diff.isEmpty()) ? "EASY" : diff.toUpperCase();
        }

        public String toCSV() {
            return id+","+examId+","+sanitize(text)+","+sanitize(optA)+","+sanitize(optB)
                  +","+sanitize(optC)+","+sanitize(optD)+","+correctAns+","+difficulty;
        }
    }

    public static class Result {
        public String username, examId;
        public int score, total;
        public Result(String u, String e, int s, int t) {
            username = u; examId = e; score = s; total = t;
        }
        public String toCSV() { return sanitize(username)+","+examId+","+score+","+total; }
    }

    public static class StudentAnswer {
        public String username, examId, questionId, selectedAnswer;
        public boolean isCorrect;
        public StudentAnswer(String u, String e, String q, String s, boolean c) {
            username = u; examId = e; questionId = q; selectedAnswer = s; isCorrect = c;
        }
        public String toCSV() {
            return sanitize(username)+","+examId+","+questionId
                  +","+sanitize(selectedAnswer)+","+isCorrect;
        }
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    public static void init() {
        new File(DIR).mkdirs();
        try {
            File f = new File(USERS);
            if (f.createNewFile()) {
                appendUser(new User("admin",   "admin",   "ADMIN",   "NONE"));
                appendUser(new User("faculty", "faculty", "FACULTY", "General"));
                appendUser(new User("student", "student", "STUDENT", "NONE"));
            }
            new File(EXAMS).createNewFile();
            new File(QUESTIONS).createNewFile();
            new File(RESULTS).createNewFile();
            new File(ANSWERS).createNewFile();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Append ────────────────────────────────────────────────────────────────

    public static void appendUser(User u)                    { append(USERS,     u.toCSV()); }
    public static void appendExam(Exam e)                    { append(EXAMS,     e.toCSV()); }
    public static void appendQuestion(Question q)            { append(QUESTIONS, q.toCSV()); }
    public static void appendResult(Result r)                { append(RESULTS,   r.toCSV()); }
    public static void appendStudentAnswer(StudentAnswer sa) { append(ANSWERS,   sa.toCSV()); }

    // ── Delete / Update ───────────────────────────────────────────────────────

    public static void deleteUser(String username) {
        rewrite(USERS, getUsers().stream()
            .filter(u -> !u.username.equals(username))
            .map(User::toCSV).collect(Collectors.toList()));
    }

    public static void deleteExam(String examId) {
        rewrite(EXAMS, getExams().stream()
            .filter(e -> !e.id.equals(examId))
            .map(Exam::toCSV).collect(Collectors.toList()));
        rewrite(QUESTIONS, getAllQuestions().stream()
            .filter(q -> !q.examId.equals(examId))
            .map(Question::toCSV).collect(Collectors.toList()));
        rewrite(RESULTS, getResults().stream()
            .filter(r -> !r.examId.equals(examId))
            .map(Result::toCSV).collect(Collectors.toList()));
        rewrite(ANSWERS, getAllStudentAnswers().stream()
            .filter(a -> !a.examId.equals(examId))
            .map(StudentAnswer::toCSV).collect(Collectors.toList()));
    }

    public static void deleteQuestion(String questionId) {
        rewrite(QUESTIONS, getAllQuestions().stream()
            .filter(q -> !q.id.equals(questionId))
            .map(Question::toCSV).collect(Collectors.toList()));
    }

    public static void updatePassword(String username, String newPassword) {
        rewrite(USERS, getUsers().stream()
            .map(u -> u.username.equals(username)
                ? new User(u.username, newPassword, u.role, u.subject) : u)
            .map(User::toCSV).collect(Collectors.toList()));
    }

    /** Update duration and distribution for an existing exam */
    public static void updateExamSettings(String examId, int easy, int medium, int hard, int duration) {
        rewrite(EXAMS, getExams().stream()
            .map(e -> e.id.equals(examId)
                ? new Exam(e.id, e.title, e.subject, e.createdBy, e.resultsVisible,
                           easy, medium, hard, duration) : e)
            .map(Exam::toCSV).collect(Collectors.toList()));
    }

    public static void setExamResultsVisible(String examId, boolean visible) {
        rewrite(EXAMS, getExams().stream()
            .map(e -> e.id.equals(examId)
                ? new Exam(e.id, e.title, e.subject, e.createdBy, visible,
                           e.easyCount, e.mediumCount, e.hardCount, e.durationMinutes) : e)
            .map(Exam::toCSV).collect(Collectors.toList()));
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    public static List<User> getUsers() {
        List<User> list = new ArrayList<>();
        for (String[] r : read(USERS)) {
            if (r.length >= 4)      list.add(new User(r[0], r[1], r[2], r[3]));
            else if (r.length >= 3) list.add(new User(r[0], r[1], r[2], "NONE"));
        }
        return list;
    }

    public static List<Exam> getExams() {
        List<Exam> list = new ArrayList<>();
        for (String[] r : read(EXAMS)) {
            if (r.length >= 9) {
                // v3: with duration
                list.add(new Exam(r[0], r[1], r[2], r[3],
                        Boolean.parseBoolean(r[4]),
                        parseInt(r[5]), parseInt(r[6]), parseInt(r[7]), parseInt(r[8])));
            } else if (r.length >= 8) {
                // v2: with distribution, no duration
                list.add(new Exam(r[0], r[1], r[2], r[3],
                        Boolean.parseBoolean(r[4]),
                        parseInt(r[5]), parseInt(r[6]), parseInt(r[7]), 0));
            } else if (r.length >= 5) {
                // v1: old format
                list.add(new Exam(r[0], r[1], r[2], r[3],
                        Boolean.parseBoolean(r[4]), 0, 0, 0, 0));
            } else if (r.length >= 2) {
                list.add(new Exam(r[0], r[1], "GENERAL", "SYSTEM", true, 0, 0, 0, 0));
            }
        }
        return list;
    }

    public static List<Exam> getExamsForSubject(String subject) {
        return getExams().stream()
            .filter(e -> e.subject.equalsIgnoreCase(subject))
            .collect(Collectors.toList());
    }

    public static Exam findExam(String examId) {
        return getExams().stream()
            .filter(e -> e.id.equals(examId))
            .findFirst().orElse(null);
    }

    /** All questions for an exam (full bank) */
    public static List<Question> getQuestions(String examId) {
        List<Question> list = new ArrayList<>();
        for (String[] r : read(QUESTIONS)) {
            if (r.length >= 9 && r[1].equals(examId))
                list.add(new Question(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8]));
            else if (r.length == 8 && r[1].equals(examId))
                list.add(new Question(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],"EASY"));
        }
        return list;
    }

    /** Questions filtered by difficulty tier for a specific exam */
    public static List<Question> getQuestionsByDifficulty(String examId, String difficulty) {
        return getQuestions(examId).stream()
            .filter(q -> q.difficulty.equalsIgnoreCase(difficulty))
            .collect(Collectors.toList());
    }

    /**
     * Core question-bank method.
     * Randomly picks easyCount from EASY tier, mediumCount from MEDIUM, hardCount from HARD.
     * Then shuffles the combined list so difficulty order isn't visible to the student.
     * Falls back to all questions if no distribution is set (old exams).
     */
    public static List<Question> getRandomQuestions(String examId,
                                                     int easyCount,
                                                     int mediumCount,
                                                     int hardCount) {
        if (easyCount == 0 && mediumCount == 0 && hardCount == 0) {
            // No distribution configured — return all questions (backward compat)
            List<Question> all = getQuestions(examId);
            Collections.shuffle(all);
            return all;
        }

        List<Question> easy   = getQuestionsByDifficulty(examId, "EASY");
        List<Question> medium = getQuestionsByDifficulty(examId, "MEDIUM");
        List<Question> hard   = getQuestionsByDifficulty(examId, "HARD");

        Collections.shuffle(easy);
        Collections.shuffle(medium);
        Collections.shuffle(hard);

        List<Question> result = new ArrayList<>();
        result.addAll(easy.subList(0,   Math.min(easyCount,   easy.size())));
        result.addAll(medium.subList(0, Math.min(mediumCount, medium.size())));
        result.addAll(hard.subList(0,   Math.min(hardCount,   hard.size())));

        Collections.shuffle(result); // hide difficulty ordering from student
        return result;
    }

    /** Counts per difficulty tier for an exam — used by faculty to see bank size */
    public static int countByDifficulty(String examId, String difficulty) {
        return (int) getQuestions(examId).stream()
            .filter(q -> q.difficulty.equalsIgnoreCase(difficulty))
            .count();
    }

    public static List<Question> getAllQuestions() {
        List<Question> list = new ArrayList<>();
        for (String[] r : read(QUESTIONS)) {
            if (r.length >= 9)
                list.add(new Question(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8]));
            else if (r.length >= 8)
                list.add(new Question(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],"EASY"));
        }
        return list;
    }

    public static List<Result> getResults() {
        List<Result> list = new ArrayList<>();
        for (String[] r : read(RESULTS)) {
            if (r.length >= 4) {
                try {
                    list.add(new Result(r[0], r[1],
                        Integer.parseInt(r[2].trim()),
                        Integer.parseInt(r[3].trim())));
                } catch (NumberFormatException ignored) {}
            }
        }
        return list;
    }

    public static List<Result> getResultsForExam(String examId) {
        return getResults().stream()
            .filter(r -> r.examId.equals(examId))
            .collect(Collectors.toList());
    }

    public static List<StudentAnswer> getStudentAnswers(String username, String examId) {
        List<StudentAnswer> list = new ArrayList<>();
        for (String[] r : read(ANSWERS))
            if (r.length >= 5 && r[0].equals(username) && r[1].equals(examId))
                list.add(new StudentAnswer(r[0],r[1],r[2],r[3],Boolean.parseBoolean(r[4])));
        return list;
    }

    public static List<StudentAnswer> getAllStudentAnswers() {
        List<StudentAnswer> list = new ArrayList<>();
        for (String[] r : read(ANSWERS))
            if (r.length >= 5)
                list.add(new StudentAnswer(r[0],r[1],r[2],r[3],Boolean.parseBoolean(r[4])));
        return list;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static String sanitize(String s) {
        if (s == null) return "NONE";
        return s.replace(",", "，").replace("\n", " ");
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }

    private static synchronized void append(String f, String line) {
        try (FileWriter fw = new FileWriter(f, true)) { fw.write(line + "\n"); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private static synchronized void rewrite(String filePath, List<String> lines) {
        try (FileWriter fw = new FileWriter(filePath, false)) {
            for (String line : lines) fw.write(line + "\n");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static List<String[]> read(String f) {
        List<String[]> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.trim().isEmpty()) list.add(line.split(","));
        } catch (Exception ignored) {}
        return list;
    }
}
