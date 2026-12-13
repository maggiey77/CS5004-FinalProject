package model;

/** An immutable arithmetic question with a scaffold and worked explanation. */
//OOD: immutability - question data cannot be modified after creation.
public record MathQuestion(int a, int b, Operation operation) {
    public int answer() {
        return switch (operation) {
            case ADD -> a + b;
            case SUB -> a - b;
            case MUL -> a * b;
            case DIV -> a / b;
        };
    }
    public boolean isCorrect(int value) { return answer() == value; }
    public String prompt() { return a + " " + operation.symbol() + " " + b; }
    public String hint() {
        return switch (operation) {
            case ADD -> b < 11 ? "Start at " + a + ". Count forward " + b + " more." : "Break " + b + " into place values. Add one place value at a time.";
            case SUB -> b < 11 ? "Start at " + a + ". Count backward " + b + " steps." : "Subtract the place-value parts of " + b + " separately.";
            case MUL -> "Think of " + b + " equal groups with " + a + " in each. Try splitting a factor into smaller parts.";
            case DIV -> "How many groups of " + b + " make " + a + "? Use a multiplication fact or repeated subtraction.";
        };
    }

    //OOD: DRY - reuses place-value logic for addition and subtraction.
    private String placeValueExplanation(boolean add) {
        if (b < 10) return "Start at " + a + " and count " + (add ? "forward " : "backward ") + b + " steps. You reach " + answer() + ".";
        int running = a;
        StringBuilder steps = new StringBuilder("Break " + b + " into place values: ");
        for (int place = 1000; place >= 1; place /= 10) {
            int part = (b / place % 10) * place;
            if (part == 0) continue;
            int next = add ? running + part : running - part;
            steps.append(running).append(add ? " + " : " − ").append(part).append(" = ").append(next).append(". ");
            running = next;
        }
        return steps.toString() + "Answer: " + answer() + ".";
    }
    public String explanation() {
        return switch (operation) {
            case ADD -> placeValueExplanation(true);
            case SUB -> placeValueExplanation(false);
            case MUL -> b > 5 ? "Split " + b + " into " + b / 2 + " and " + (b - b / 2) + ": " + (a * (b / 2)) + " + " + (a * (b - b / 2)) + " = " + answer() + "." : "Add " + a + " a total of " + b + " times to get " + answer() + ".";
            case DIV -> "Find the missing factor: " + b + " × " + answer() + " = " + a + ". So " + prompt() + " = " + answer() + ".";
        };
    }
}
