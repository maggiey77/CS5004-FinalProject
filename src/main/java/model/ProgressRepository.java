package model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/** Stores one checkpoint per explorer separately from completed results. */
public final class ProgressRepository {
    private static final int FORMAT_VERSION = 1;
    private final Path directory;

    public ProgressRepository(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    private Path file(String name) {
        String key = StudentRepository.validateName(name).toLowerCase(Locale.ROOT);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            return directory.resolve(HexFormat.of().formatHex(digest) + ".progress");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable.", e);
        }
    }

    public Quiz load(String name) throws IOException {
        Path file = file(name);
        if (Files.notExists(file)) return null;
        //OOD: Resource Management - automatically closes the input stream using try-with-resources.
        try (var in = new DataInputStream(Files.newInputStream(file))) {
            if (in.readInt() != FORMAT_VERSION) throw new IOException("Unsupported progress file version.");
            return Quiz.readProgress(in);
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            throw new IOException("The saved expedition could not be read.", e);
        }
    }

    public void save(String name, Quiz quiz) throws IOException {
        Path target = file(name);
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "quiz-", ".tmp");
        try {
            try (var out = new DataOutputStream(Files.newOutputStream(temporary))) {
                out.writeInt(FORMAT_VERSION);
                quiz.writeProgress(out);
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public void clear(String name) throws IOException {
        Files.deleteIfExists(file(name));
    }
}
