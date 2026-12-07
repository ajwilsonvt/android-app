package org.example.pocketmath.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates expressions exactly over 64-bit integers.
 *
 * Every operation is checked: overflow, division by zero, inexact division
 * and negative exponents are reported with the position of the operator
 * responsible. There is no floating point anywhere, so results are never
 * rounded. Each reduction is recorded as a Step for the explanation.
 */
public final class Evaluator {

    private Evaluator() {
    }

    public static Evaluation evaluate(String input) throws EvaluationException {
        Node tree = Parser.parse(input);
        List<Step> steps = new ArrayList<Step>();
        long value = evaluate(tree, steps);
        return new Evaluation(value, steps, tree);
    }

    private static long evaluate(Node node, List<Step> steps) throws EvaluationException {
        if (node instanceof Node.Literal) {
            return ((Node.Literal) node).value;
        }
        if (node instanceof Node.Negate) {
            long operand = evaluate(((Node.Negate) node).operand, steps);
            try {
                long result = CheckedMath.negate(operand);
                steps.add(new Step(Operator.SUBTRACT, 0, operand, result, true, node));
                return result;
            } catch (ArithmeticException e) {
                throw overflow(node, "−(" + operand + ")");
            }
        }
        Node.Binary binary = (Node.Binary) node;
        long left = evaluate(binary.left, steps);
        long right = evaluate(binary.right, steps);
        long result = apply(binary, left, right);
        steps.add(new Step(binary.operator, left, right, result, false, binary));
        return result;
    }

    private static long apply(Node.Binary node, long left, long right) throws EvaluationException {
        String text = left + " " + node.operator.symbol() + " " + right;
        try {
            switch (node.operator) {
                case ADD:
                    return CheckedMath.add(left, right);
                case SUBTRACT:
                    return CheckedMath.subtract(left, right);
                case MULTIPLY:
                    return CheckedMath.multiply(left, right);
                case DIVIDE:
                    if (right == 0) {
                        throw new EvaluationException(EvaluationException.Kind.DIVISION_BY_ZERO, node.position,
                                "Cannot divide " + left + " by zero");
                    }
                    if (left % right != 0) {
                        throw new EvaluationException(EvaluationException.Kind.NOT_A_WHOLE_NUMBER, node.position,
                                text + " is not a whole number (remainder " + (left % right) + ")");
                    }
                    return CheckedMath.divide(left, right);
                case REMAINDER:
                    if (right == 0) {
                        throw new EvaluationException(EvaluationException.Kind.DIVISION_BY_ZERO, node.position,
                                "Cannot divide " + left + " by zero");
                    }
                    return left % right;
                case POWER:
                    if (right < 0) {
                        throw new EvaluationException(EvaluationException.Kind.NEGATIVE_EXPONENT, node.position,
                                text + " would not be a whole number");
                    }
                    return CheckedMath.power(left, right);
                default:
                    throw new IllegalStateException("unknown operator " + node.operator);
            }
        } catch (ArithmeticException e) {
            throw overflow(node, text);
        }
    }

    private static EvaluationException overflow(Node node, String text) {
        return new EvaluationException(EvaluationException.Kind.OVERFLOW, node.position,
                text + " is outside the range of a 64-bit integer");
    }
}
