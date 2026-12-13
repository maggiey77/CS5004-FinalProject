package model;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Stores completed sessions in a local CSV file; names are validated before writing. */
public final class StudentRepository {
    private final Path file;
    public StudentRepository(Path file) { this.file = file.toAbsolutePath().normalize(); }
    public Path path() { return file; }
    //OOD: Input Validation - validates student names before accessing stored data.
    public static String validateName(String name) {
        String clean = name == null ? "" : name.strip();
        if (clean.length() < 1 || clean.length() > 40 || !clean.matches("[\\p{L}\\p{N} ._'-]+") || !Character.isLetterOrDigit(clean.codePointAt(0)))
            throw new IllegalArgumentException("Enter a name beginning with a letter or number (1–40 characters).");
        return clean;
    }
    public synchronized void save(QuizResult result) throws IOException {
        String name = validateName(result.student());
        if (load(name).contains(result)) return;
        Files.createDirectories(file.getParent());
        if (!Files.exists(file) || Files.size(file) == 0) Files.writeString(file,
                "student,date,topic,startLevel,endLevel,firstCorrect,retryCorrect,total\n");
        Files.writeString(file, String.join(",", name, result.date().toString(), result.topic(),
                String.valueOf(result.startingLevel()), String.valueOf(result.endingLevel()),
                String.valueOf(result.firstCorrect()), String.valueOf(result.rescued()), String.valueOf(result.total())) + "\n",
                StandardOpenOption.APPEND);
    }
    public synchronized List<QuizResult> load(String name) throws IOException {
        String clean = validateName(name);
        List<QuizResult> results = new ArrayList<>();
        if (!Files.exists(file)) return results;
        for (String line : Files.readAllLines(file).stream().skip(1).toList()) {
            String[] p = line.split(",", -1);
            if (p.length == 8 && p[0].equalsIgnoreCase(clean)) {
                try { results.add(new QuizResult(p[0], Instant.parse(p[1]), p[2], Integer.parseInt(p[3]),
                        Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]), Integer.parseInt(p[7]))); }
                catch (RuntimeException ex) { throw new IOException("A saved result is damaged.", ex); }
            }
        }
        return results;
    }
}
