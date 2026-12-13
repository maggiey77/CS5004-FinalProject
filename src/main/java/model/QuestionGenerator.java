package model;

import java.util.Random;

/** Generates whole-number questions appropriate for a selected level. */
public final class QuestionGenerator {
    private final Random random;

    //OOD: Testability - accepts a Random instance to support reproducible unit tests.
    public QuestionGenerator(Random random) { this.random = random; }

    public MathQuestion next(Level level, Operation preferred) {
        int count = Math.min(4, level.number() + 1);
        Operation[] operations = Operation.values();
        Operation op = preferred != null && preferred.ordinal() < count
                ? preferred : operations[random.nextInt(count)];
        int max = level.maximum();
        int min = level.number() >= 3 ? max / 10 : 1;
        return switch (op) {
            case ADD -> {
                int a = between(min, max - min);
                yield new MathQuestion(a, between(min, max - a), op);
            }
            case SUB -> {
                int a = between(min + 1, max);
                yield new MathQuestion(a, between(1, a), op);
            }
            case MUL -> new MathQuestion(between(2, level.factor()), between(2, level.factor()), op);
            case DIV -> {
                int divisor = between(2, level.factor());
                yield new MathQuestion(divisor * between(2, level.factor()), divisor, op);
            }
        };
    }
    private int between(int low, int high) { return low + random.nextInt(high - low + 1); }
}
