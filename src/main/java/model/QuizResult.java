package model;

import java.time.Instant;

/** Persistent summary of a completed expedition. */
public record QuizResult(String student, Instant date, String topic, int startingLevel, int endingLevel,
                         int firstCorrect, int rescued, int total) {
    public int accuracy() { return total == 0 ? 0 : (int) Math.round(firstCorrect * 100.0 / total); }
}
