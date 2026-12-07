package org.example.pocketmath;

import android.content.res.Resources;
import java.text.NumberFormat;
import java.util.List;
import org.example.pocketmath.engine.EvaluationException;
import org.example.pocketmath.engine.Step;

/** Turns engine results and errors into localized, resource-based text. */
final class Explanations {

    private Explanations() {
    }

    static String number(long value) {
        return NumberFormat.getIntegerInstance().format(value);
    }

    static String steps(Resources resources, List<Step> steps) {
        if (steps.isEmpty()) {
            return resources.getString(R.string.no_steps);
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) {
                text.append('\n');
            }
            text.append(step(resources, steps.get(i), i));
        }
        return text.toString();
    }

    /** One numbered step; index is zero-based. */
    static String step(Resources resources, Step step, int index) {
        String line = step.negation
                ? resources.getString(R.string.step_negation, number(step.right), number(step.result))
                : resources.getString(R.string.step_binary, number(step.left), step.operator.symbol(),
                        number(step.right), number(step.result));
        return resources.getString(R.string.step_numbered, index + 1, line);
    }

    static String error(Resources resources, EvaluationException e) {
        String message = resources.getString(messageFor(e.getKind()));
        return e.getPosition() >= 0
                ? resources.getString(R.string.error_at_position, message, e.getPosition() + 1)
                : message;
    }

    private static int messageFor(EvaluationException.Kind kind) {
        switch (kind) {
            case EMPTY:
                return R.string.error_empty;
            case TOO_LONG:
                return R.string.error_too_long;
            case TOO_DEEP:
                return R.string.error_too_deep;
            case UNEXPECTED_CHARACTER:
                return R.string.error_unexpected_character;
            case MISSING_OPERAND:
                return R.string.error_missing_operand;
            case MISSING_CLOSING_PARENTHESIS:
                return R.string.error_missing_parenthesis;
            case NUMBER_TOO_LARGE:
                return R.string.error_number_too_large;
            case OVERFLOW:
                return R.string.error_overflow;
            case DIVISION_BY_ZERO:
                return R.string.error_division_by_zero;
            case NOT_A_WHOLE_NUMBER:
                return R.string.error_not_whole;
            case NEGATIVE_EXPONENT:
                return R.string.error_negative_exponent;
            case UNEXPECTED_TOKEN:
            default:
                return R.string.error_unexpected_token;
        }
    }
}
