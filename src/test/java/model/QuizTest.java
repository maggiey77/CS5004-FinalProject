package model;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuizTest {
    @Test void wrongRetryCountsAsOneQuestionAndHintWorks() {
        Quiz q = new Quiz("Alex", Level.TRICERATOPS, null, new Random(42));
        for (int i = 0; i < 3; i++) {
            int wrong = q.question().answer() + 1;
            assertEquals(Quiz.Feedback.HINT, q.submit(wrong));
            assertFalse(q.resolved());
            assertEquals(Quiz.Feedback.SOLUTION, q.submit(wrong));
            assertTrue(q.resolved());
            if (i < 2) assertEquals(Level.TRICERATOPS, q.nextLevel());
            q.advance();
        }
        assertEquals(Level.STEGOSAURUS, q.questionLevel());
        assertEquals(3, q.completed());
    }
    @Test void firstTryAndRescuedAreRecordedSeparately() {
        Quiz q = new Quiz("Alex", Level.BRACHIOSAURUS, Operation.ADD, new Random(1));
        assertEquals(Quiz.Feedback.CORRECT, q.submit(q.question().answer())); q.advance();
        q.submit(q.question().answer()+1);
        assertEquals(Quiz.Feedback.RETRY_CORRECT, q.submit(q.question().answer())); q.advance();
        for(int i=2;i<10;i++){q.submit(q.question().answer());q.advance();}
        assertTrue(q.finished()); assertEquals(90,q.result().accuracy()); assertEquals(1,q.result().rescued());
        assertThrows(IllegalStateException.class,()->q.submit(1));
    }
}
