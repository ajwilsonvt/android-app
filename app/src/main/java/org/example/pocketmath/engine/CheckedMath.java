package org.example.pocketmath.engine;

/**
 * Exact 64-bit integer arithmetic that reports overflow instead of wrapping.
 *
 * java.lang.Math.addExact and friends only exist on Android API 24+, so the
 * checks are written out here using the standard sign and range tests.
 */
public final class CheckedMath {

    private CheckedMath() {
    }

    public static long add(long a, long b) throws ArithmeticException {
        long result = a + b;
        // Overflow happened if both operands share a sign the result lacks.
        if (((a ^ result) & (b ^ result)) < 0) {
            throw new ArithmeticException("overflow");
        }
        return result;
    }

    public static long subtract(long a, long b) throws ArithmeticException {
        long result = a - b;
        // Overflow happened if the operands differ in sign and the result's sign differs from a.
        if (((a ^ b) & (a ^ result)) < 0) {
            throw new ArithmeticException("overflow");
        }
        return result;
    }

    public static long multiply(long a, long b) throws ArithmeticException {
        if (a == 0 || b == 0) {
            return 0;
        }
        long result = a * b;
        if ((a == -1 && b == Long.MIN_VALUE) || (b == -1 && a == Long.MIN_VALUE) || result / b != a) {
            throw new ArithmeticException("overflow");
        }
        return result;
    }

    public static long negate(long a) throws ArithmeticException {
        if (a == Long.MIN_VALUE) {
            throw new ArithmeticException("overflow");
        }
        return -a;
    }

    /** Exact division; the caller has already rejected zero and inexact results. */
    public static long divide(long a, long b) throws ArithmeticException {
        if (a == Long.MIN_VALUE && b == -1) {
            throw new ArithmeticException("overflow");
        }
        return a / b;
    }

    /** Exponentiation by squaring with every intermediate product checked. */
    public static long power(long base, long exponent) throws ArithmeticException {
        long result = 1;
        long factor = base;
        long remaining = exponent;
        while (remaining > 0) {
            if ((remaining & 1) == 1) {
                result = multiply(result, factor);
            }
            remaining >>= 1;
            if (remaining > 0) {
                factor = multiply(factor, factor);
            }
        }
        return result;
    }
}
