package org.example.pocketmath.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class CheckedMathTest {

    private interface Operation {
        long run();
    }

    private static void assertOverflow(Operation operation) {
        try {
            operation.run();
            fail("expected overflow");
        } catch (ArithmeticException expected) {
            assertEquals("overflow", expected.getMessage());
        }
    }

    @Test
    public void acceptsResultsExactlyAtTheLimits() {
        assertEquals(Long.MAX_VALUE, CheckedMath.add(Long.MAX_VALUE - 1, 1));
        assertEquals(Long.MIN_VALUE, CheckedMath.subtract(Long.MIN_VALUE + 1, 1));
        assertEquals(Long.MIN_VALUE, CheckedMath.multiply(Long.MIN_VALUE, 1));
        assertEquals(Long.MAX_VALUE, CheckedMath.negate(-Long.MAX_VALUE));
        assertEquals(Long.MIN_VALUE, CheckedMath.power(-2, 63));
        assertEquals(-1L, CheckedMath.power(-1, Long.MAX_VALUE));
        assertEquals(1L, CheckedMath.power(-1, Long.MAX_VALUE - 1));
        assertEquals(0L, CheckedMath.power(0, 5));
    }

    @Test
    public void detectsEveryOverflow() {
        assertOverflow(new Operation() { public long run() { return CheckedMath.add(Long.MAX_VALUE, 1); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.add(Long.MIN_VALUE, -1); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.subtract(Long.MIN_VALUE, 1); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.subtract(0, Long.MIN_VALUE); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.multiply(Long.MIN_VALUE, -1); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.multiply(-1, Long.MIN_VALUE); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.multiply(4294967296L, 4294967296L); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.negate(Long.MIN_VALUE); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.divide(Long.MIN_VALUE, -1); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.power(2, 63); } });
        assertOverflow(new Operation() { public long run() { return CheckedMath.power(10, 19); } });
    }
}
