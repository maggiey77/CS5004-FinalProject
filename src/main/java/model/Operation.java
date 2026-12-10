package model;

/** Supported arithmetic operations. */
public enum Operation {
    ADD("+"), SUB("−"), MUL("×"), DIV("÷");
    private final String symbol;
    Operation(String symbol) { this.symbol = symbol; }
    public String symbol() { return symbol; }
}
