package org.example.pocketmath.engine;

/** Binary operators with the symbol used when explaining steps. */
public enum Operator {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷"),
    REMAINDER("mod"),
    POWER("^");

    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }
}
