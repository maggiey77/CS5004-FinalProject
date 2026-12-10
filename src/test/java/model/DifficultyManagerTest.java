package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DifficultyManagerTest {
    @Test void correctAnswersNeverPromote() {
        DifficultyManager d = new DifficultyManager(Level.TRICERATOPS);
        for (int i = 0; i < 20; i++) assertFalse(d.recordFirstAttempt(true));
        assertEquals(Level.TRICERATOPS, d.level());
    }
    @Test void exactlyThreeWrongDowngrade() {
        DifficultyManager d = new DifficultyManager(Level.TREX);
        assertFalse(d.recordFirstAttempt(false)); assertFalse(d.recordFirstAttempt(false));
        assertTrue(d.recordFirstAttempt(false));
        assertEquals(Level.VELOCIRAPTOR, d.level()); assertEquals(0, d.consecutiveWrong());
    }
    @Test void correctAnswerResetsAndMinimumIsSafe() {
        DifficultyManager d = new DifficultyManager(Level.BRACHIOSAURUS);
        d.recordFirstAttempt(false); d.recordFirstAttempt(false); d.recordFirstAttempt(true);
        assertEquals(0, d.consecutiveWrong());
        for (int i = 0; i < 9; i++) assertFalse(d.recordFirstAttempt(false));
        assertEquals(Level.BRACHIOSAURUS, d.level());
    }
}
