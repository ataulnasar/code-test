package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void calculate_addAndMultiplies_calculateCorrectly() {
        assertEquals(7, calculator.calculate("3 * 2 + 1"));
        assertEquals(11, calculator.calculate("1 + 2 * 5"));
    }

    @Test
    void calculate_addAndMultipliesWithNegativeNumber_calculateCorrectly() {
        assertEquals(0,  calculator.calculate("3 * -2 + 6"));
        assertEquals(-7, calculator.calculate("-5 - 2"));
        assertEquals(-15, calculator.calculate("-5 * 3"));
    }

    @Test
    void calculate_divisionTruncatesTowardZero_calculateCorrectly() {
        assertEquals(2, calculator.calculate("8 / 3"));    // 2.66 -> 2
        assertEquals(-2, calculator.calculate("-8 / 3"));  // -2.66 -> -2
        assertEquals(-2, calculator.calculate("8 / -3"));   // -2.66 -> -2 (Java truncates toward 0)
    }

    @Test
    void calculate_whiteSpaceTokens_calculateCorrectly() {
        assertEquals(5, calculator.calculate("   2   +   3   "));
        assertEquals(5, calculator.calculate("\t2 + 3\n"));
    }

    @Test
    void calculate_emptyOrNullToken_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(null));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("   "));
    }

    @Test
    void calculate_invalidToken_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("2 ~ 3"));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate("two + 3"));
    }

    @Test
    void division_by_zero() {
        assertThrows(ArithmeticException.class, () -> calculator.calculate("10 / 0"));
    }

    @Test
    void not_enough_operands() {
        assertThrows(IllegalStateException.class, () -> calculator.calculate("2 +"));
    }
}
