package org.example.pocketmath.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class EvaluatorTest {

    private static long value(String expression) throws EvaluationException {
        return Evaluator.evaluate(expression).value;
    }

    private static void assertFails(String expression, EvaluationException.Kind kind, int position) {
        try {
            Evaluator.evaluate(expression);
            fail("expected " + kind + " for " + expression);
        } catch (EvaluationException e) {
            assertEquals(expression, kind, e.getKind());
            assertEquals(expression + " position", position, e.getPosition());
        }
    }

    @Test
    public void followsPrecedenceAndAssociativity() throws EvaluationException {
        assertEquals(14, value("2 + 3 * 4"));
        assertEquals(20, value("(2 + 3) * 4"));
        assertEquals(1, value("10 - 4 - 5"));
        assertEquals(2, value("24 / 4 / 3"));
        assertEquals(512, value("2 ^ 3 ^ 2"));
        assertEquals(-4, value("-2 ^ 2"));
        assertEquals(4, value("(-2) ^ 2"));
        assertEquals(1, value("7 % 3"));
        assertEquals(-1, value("-7 % 3"));
        assertEquals(5, value("--5"));
        assertEquals(6, value("2 × 3"));
        assertEquals(3, value("9 ÷ 3"));
        assertEquals(-1, value("2 − 3"));
    }

    @Test
    public void handlesTheEdgesOfTheLongRange() throws EvaluationException {
        assertEquals(Long.MAX_VALUE, value("9223372036854775807"));
        assertEquals(Long.MIN_VALUE, value("-9223372036854775807 - 1"));
        assertEquals(Long.MAX_VALUE, value("9223372036854775806 + 1"));
        assertEquals(Long.MIN_VALUE, value("(-2) ^ 63"));
        assertEquals(4611686018427387904L, value("2 ^ 62"));
        assertEquals(1, value("0 ^ 0"));
        assertEquals(0, value("(-9223372036854775807 - 1) % -1"));
    }

    @Test
    public void reportsOverflowAtTheResponsibleOperator() {
        assertFails("9223372036854775807 + 1", EvaluationException.Kind.OVERFLOW, 20);
        assertFails("-9223372036854775807 - 2", EvaluationException.Kind.OVERFLOW, 21);
        assertFails("3037000500 * 3037000500", EvaluationException.Kind.OVERFLOW, 11);
        assertFails("2 ^ 63", EvaluationException.Kind.OVERFLOW, 2);
        assertFails("-2 ^ 63", EvaluationException.Kind.OVERFLOW, 3);
        assertFails("-(-9223372036854775807 - 1)", EvaluationException.Kind.OVERFLOW, 0);
        assertFails("(-9223372036854775807 - 1) / -1", EvaluationException.Kind.OVERFLOW, 27);
        assertFails("(-9223372036854775807 - 1) * -1", EvaluationException.Kind.OVERFLOW, 27);
    }

    @Test
    public void refusesToRound() {
        assertFails("7 / 2", EvaluationException.Kind.NOT_A_WHOLE_NUMBER, 2);
        assertFails("2 ^ -1", EvaluationException.Kind.NEGATIVE_EXPONENT, 2);
        assertFails("1 / 0", EvaluationException.Kind.DIVISION_BY_ZERO, 2);
        assertFails("1 % (2 - 2)", EvaluationException.Kind.DIVISION_BY_ZERO, 2);
    }

    @Test
    public void reportsSyntaxErrorsWithPositions() {
        assertFails("", EvaluationException.Kind.EMPTY, -1);
        assertFails("   ", EvaluationException.Kind.EMPTY, -1);
        assertFails("2 + x", EvaluationException.Kind.UNEXPECTED_CHARACTER, 4);
        assertFails("2.5", EvaluationException.Kind.UNEXPECTED_CHARACTER, 1);
        assertFails("2 +", EvaluationException.Kind.MISSING_OPERAND, 3);
        assertFails("* 2", EvaluationException.Kind.UNEXPECTED_TOKEN, 0);
        assertFails("(1 + 2", EvaluationException.Kind.MISSING_CLOSING_PARENTHESIS, 6);
        assertFails("1 + 2)", EvaluationException.Kind.UNEXPECTED_TOKEN, 5);
        assertFails("2 3", EvaluationException.Kind.UNEXPECTED_TOKEN, 2);
        assertFails("()", EvaluationException.Kind.UNEXPECTED_TOKEN, 1);
        assertFails("9223372036854775808", EvaluationException.Kind.NUMBER_TOO_LARGE, 0);
        assertFails("1 + 123456789012345678901234567890", EvaluationException.Kind.NUMBER_TOO_LARGE, 4);
    }

    @Test
    public void rejectsHostileSizes() {
        StringBuilder deep = new StringBuilder();
        for (int i = 0; i < 70; i++) {
            deep.append('(');
        }
        deep.append('1');
        for (int i = 0; i < 70; i++) {
            deep.append(')');
        }
        try {
            Evaluator.evaluate(deep.toString());
            fail("expected TOO_DEEP");
        } catch (EvaluationException e) {
            assertEquals(EvaluationException.Kind.TOO_DEEP, e.getKind());
        }
        StringBuilder minuses = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            minuses.append('-');
        }
        try {
            Evaluator.evaluate(minuses.append('1').toString());
            fail("expected TOO_DEEP");
        } catch (EvaluationException e) {
            assertEquals(EvaluationException.Kind.TOO_DEEP, e.getKind());
        }
        StringBuilder longInput = new StringBuilder();
        for (int i = 0; i < 101; i++) {
            longInput.append("1+");
        }
        assertFails(longInput.toString(), EvaluationException.Kind.TOO_LONG, -1);
    }

    @Test
    public void explainsEveryReductionInOrder() throws EvaluationException {
        Evaluation evaluation = Evaluator.evaluate("(2 + 3) * -4");
        assertEquals(3, evaluation.steps.size());
        assertEquals("2 + 3 = 5", evaluation.steps.get(0).toString());
        assertEquals("−(4) = -4", evaluation.steps.get(1).toString());
        assertEquals("5 × -4 = -20", evaluation.steps.get(2).toString());
        assertEquals(-20, evaluation.value);
        assertEquals(0, Evaluator.evaluate("42").steps.size());
    }
}
