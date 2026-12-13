package model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.Random;

/** Coordinates attempts, hints, scoring, and adaptation for one expedition. */
public final class Quiz {
    public static final int LENGTH = 10;
    public enum Feedback { CORRECT, HINT, RETRY_CORRECT, SOLUTION }
    private final String student;
    private final Level initial;
    private final Operation topic;
    // OOD: Composition - a quiz contains a difficulty manager and a question generator.
    private final DifficultyManager difficulty;
    private final QuestionGenerator generator;
    private MathQuestion question;
    private Level questionLevel;
    private int completed, firstCorrect, rescued, attempts;
    private boolean resolved, downgraded;
    private Feedback feedback;
    private QuizResult result;

    public Quiz(String student, Level initial, Operation topic, Random random) {
        this(student, initial, topic, random, new DifficultyManager(initial));
        newQuestion();
    }

    private Quiz(String student, Level initial, Operation topic, Random random, DifficultyManager difficulty) {
        this.student = student; this.initial = initial; this.topic = topic;
        this.difficulty = difficulty;
        generator = new QuestionGenerator(random);
    }

    void writeProgress(DataOutputStream out) throws IOException {
        out.writeUTF(student);
        out.writeUTF(initial.name());
        out.writeUTF(topic == null ? "" : topic.name());
        out.writeUTF(difficulty.level().name());
        out.writeInt(difficulty.consecutiveWrong());
        out.writeUTF(questionLevel.name());
        out.writeInt(question.a());
        out.writeInt(question.b());
        out.writeUTF(question.operation().name());
        out.writeInt(completed);
        out.writeInt(firstCorrect);
        out.writeInt(rescued);
        out.writeInt(attempts);
        out.writeBoolean(resolved);
        out.writeBoolean(downgraded);
        out.writeUTF(feedback == null ? "" : feedback.name());
        out.writeUTF(result == null ? "" : result.date().toString());
    }

    static Quiz readProgress(DataInputStream in) throws IOException {
        String student = StudentRepository.validateName(in.readUTF());
        Level initial = Level.valueOf(in.readUTF());
        String topicName = in.readUTF();
        Operation topic = topicName.isEmpty() ? null : Operation.valueOf(topicName);
        DifficultyManager difficulty = new DifficultyManager(Level.valueOf(in.readUTF()), in.readInt());
        Quiz quiz = new Quiz(student, initial, topic, new Random(), difficulty);
        quiz.questionLevel = Level.valueOf(in.readUTF());
        quiz.question = new MathQuestion(in.readInt(), in.readInt(), Operation.valueOf(in.readUTF()));
        quiz.completed = in.readInt();
        quiz.firstCorrect = in.readInt();
        quiz.rescued = in.readInt();
        quiz.attempts = in.readInt();
        quiz.resolved = in.readBoolean();
        quiz.downgraded = in.readBoolean();
        String feedback = in.readUTF();
        quiz.feedback = feedback.isEmpty() ? null : Feedback.valueOf(feedback);
        String date = in.readUTF();
        if (!date.isEmpty()) quiz.result = quiz.makeResult(Instant.parse(date));
        return quiz;
    }
    private void newQuestion() {
        questionLevel = difficulty.level();
        question = generator.next(questionLevel, topic);
        attempts = 0; resolved = false; downgraded = false; feedback = null;
    }
    /** Evaluate an answer; retries never affect the adaptation streak. */
    public Feedback submit(int value) {
        // OOD: Defensive Programming - prevents submissions in an invalid quiz state.
        if (resolved || finished()) throw new IllegalStateException("Move to the next question first.");
        attempts++;
        boolean correct = question.isCorrect(value);
        if (attempts == 1) {
            //OOD: Delegation - delegates difficulty adjustment to difficultyManager.
            downgraded = difficulty.recordFirstAttempt(correct);
            if (correct) { firstCorrect++; feedback = Feedback.CORRECT; }
            else { feedback = Feedback.HINT; return feedback; }
        } else {
            if (correct) { rescued++; feedback = Feedback.RETRY_CORRECT; }
            else { feedback = Feedback.SOLUTION; }
        }
        resolved = true;
        completed++;
        if (finished()) result = makeResult(Instant.now());
        return feedback;
    }

    private QuizResult makeResult(Instant date) {
        return new QuizResult(student, date, topic == null ? "Mixed" : topic.name(), initial.number(),
                difficulty.level().number(), firstCorrect, rescued, LENGTH);
    }
    /** Advance only once the current question has been resolved. */
    public void advance() {
        if (!resolved) throw new IllegalStateException("Finish this question first.");
        if (!finished()) newQuestion();
    }
    public MathQuestion question() { return question; }
    public Level questionLevel() { return questionLevel; }
    public Level nextLevel() { return difficulty.level(); }
    public int consecutiveWrong() { return difficulty.consecutiveWrong(); }
    public boolean downgraded() { return downgraded; }
    public int number() { return resolved ? completed : completed + 1; }
    public int completed() { return completed; }
    public int firstCorrect() { return firstCorrect; }
    public int rescued() { return rescued; }
    public int attempts() { return attempts; }
    public boolean resolved() { return resolved; }
    public boolean finished() { return completed == LENGTH; }
    public Feedback feedback() { return feedback; }
    public QuizResult result() { return result; }
}
