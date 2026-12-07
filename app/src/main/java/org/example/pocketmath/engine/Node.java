package org.example.pocketmath.engine;

/** A node of the parsed expression tree. Immutable. */
public abstract class Node {

    /** Where this node starts in the input, for error positions. */
    public final int position;

    Node(int position) {
        this.position = position;
    }

    /** An integer literal. */
    public static final class Literal extends Node {
        public final long value;

        Literal(long value, int position) {
            super(position);
            this.value = value;
        }
    }

    /** Unary negation. */
    public static final class Negate extends Node {
        public final Node operand;

        Negate(Node operand, int position) {
            super(position);
            this.operand = operand;
        }
    }

    /** A binary operation; the position is the operator's. */
    public static final class Binary extends Node {
        public final Operator operator;
        public final Node left;
        public final Node right;

        Binary(Operator operator, Node left, Node right, int position) {
            super(position);
            this.operator = operator;
            this.left = left;
            this.right = right;
        }
    }
}
