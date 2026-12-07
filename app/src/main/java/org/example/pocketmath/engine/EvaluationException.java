package org.example.pocketmath.engine;

/**
 * Why an expression could not be evaluated, and where. The kind and position
 * let the UI show a translated message and point at the offending character.
 */
public final class EvaluationException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Every way an expression can fail. */
    public enum Kind {
        EMPTY,
        TOO_LONG,
        TOO_DEEP,
        UNEXPECTED_CHARACTER,
        UNEXPECTED_TOKEN,
        MISSING_OPERAND,
        MISSING_CLOSING_PARENTHESIS,
        NUMBER_TOO_LARGE,
        OVERFLOW,
        DIVISION_BY_ZERO,
        NOT_A_WHOLE_NUMBER,
        NEGATIVE_EXPONENT
    }

    private final Kind kind;
    private final int position;

    public EvaluationException(Kind kind, int position, String message) {
        super(message);
        this.kind = kind;
        this.position = position;
    }

    public Kind getKind() {
        return kind;
    }

    /** Zero-based index into the input, or -1 when the whole expression is at fault. */
    public int getPosition() {
        return position;
    }
}
