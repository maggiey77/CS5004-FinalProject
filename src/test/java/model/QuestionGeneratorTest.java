package model;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestionGeneratorTest {
    @Test void generatesValidQuestions() {
        QuestionGenerator generator = new QuestionGenerator(new Random(123));
        for(Level level:Level.values()) for(int i=0;i<100;i++){
            MathQuestion q=generator.next(level,null);
            assertTrue(q.answer()>=0); assertTrue(q.isCorrect(q.answer()));
            assertTrue(q.operation().ordinal()<Math.min(4,level.number()+1));
            if(q.operation()==Operation.DIV) assertEquals(0,q.a()%q.b());
            if(q.operation()==Operation.ADD) assertTrue(q.answer()<=level.maximum());
            assertFalse(q.hint().isBlank()); assertFalse(q.explanation().isBlank());
        }
    }
}
