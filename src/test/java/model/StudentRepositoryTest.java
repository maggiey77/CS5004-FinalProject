package model;

import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class StudentRepositoryTest {
    @TempDir Path temporary;
    @Test void savesAndLoadsLocalData() throws Exception {
        StudentRepository r=new StudentRepository(temporary.resolve("data/results.csv"));
        QuizResult result=new QuizResult("Alex", Instant.parse("2026-01-01T12:00:00Z"), "Mixed", 3,2,7,1,10);
        assertTrue(r.load("Alex").isEmpty());r.save(result);
        assertEquals(result,r.load("alex").get(0));assertTrue(r.load("Other").isEmpty());
        assertEquals(70,result.accuracy());
    }
    @Test void rejectsInvalidNames() { assertThrows(IllegalArgumentException.class,()->new Student("x,y")); }
}
