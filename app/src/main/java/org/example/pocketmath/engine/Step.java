package org.example.pocketmath.engine;

/** One reduction performed while evaluating: "left operator right = result". */
public final class Step {

    public final Operator operator;
    public final long left;
    public final long right;
    public final long result;
    /** True for unary negation, where only {@code right} is meaningful. */
    public final boolean negation;
    /** The tree node this step reduced. */
    public final Node node;

    Step(Operator operator, long left, long right, long result, boolean negation, Node node) {
        this.node = node;
        this.operator = operator;
        this.left = left;
        this.right = right;
        this.result = result;
        this.negation = negation;
    }

    @Override
    public String toString() {
        if (negation) {
            return "−(" + right + ") = " + result;
        }
        return left + " " + operator.symbol() + " " + right + " = " + result;
    }
}
