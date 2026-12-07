package org.example.pocketmath.engine;

/** A node of the parsed expression tree. Immutable. */
public abstract class Node {

    /** The operator or literal that defines this node, for error positions. */
    public final int position;
    private int start;
    private int end;

    Node(int position, int start, int end) {
        this.position = position;
        this.start = start;
        this.end = end;
    }

    /** First character of this sub-expression, including its parentheses. */
    public final int start() {
        return start;
    }

    /** One past the last character of this sub-expression. */
    public final int end() {
        return end;
    }

    /** Called by the parser when this node turns out to be inside parentheses. */
    final void widen(int newStart, int newEnd) {
        start = newStart;
        end = newEnd;
    }

    /** An integer literal. */
    public static final class Literal extends Node {
        public final long value;

        Literal(long value, int position, int length) {
            super(position, position, position + length);
            this.value = value;
        }
    }

    /** Unary negation. */
    public static final class Negate extends Node {
        public final Node operand;

        Negate(Node operand, int position) {
            super(position, position, operand.end());
            this.operand = operand;
        }
    }

    /** A binary operation; the position is the operator's. */
    public static final class Binary extends Node {
        public final Operator operator;
        public final Node left;
        public final Node right;

        Binary(Operator operator, Node left, Node right, int position) {
            super(position, left.start(), right.end());
            this.operator = operator;
            this.left = left;
            this.right = right;
        }
    }
}
