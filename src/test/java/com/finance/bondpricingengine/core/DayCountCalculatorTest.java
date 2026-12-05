
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class DayCountCalculatorTest {

    private final DayCountCalculator calculator =
            new DayCountCalculator();

    @Test
    void shouldCalculateACT365FixedCorrectly() {

        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal expected = new BigDecimal("181")
                .divide(new BigDecimal("365"),
                        java.math.MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldCalculateACT360Correctly() {

        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.ACT_360
        );

        BigDecimal expected = new BigDecimal("181")
                .divide(new BigDecimal("360"),
                        java.math.MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldCalculateThirty360USCorrectly() {

        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.THIRTY_360_US
        );

        BigDecimal expected = new BigDecimal("151")
                .divide(new BigDecimal("360"),
                        java.math.MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldHandleFebruaryMonthEndInThirty360US() {

        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2026, 3, 31),
                DayCountConvention.THIRTY_360_US
        );

        BigDecimal expected = new BigDecimal("30")
                .divide(new BigDecimal("360"),
                        java.math.MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldRejectNullDates() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateYearFraction(
                        null,
                        LocalDate.of(2026, 7, 1),
                        DayCountConvention.ACT_365_FIXED
                ));
    }

    @Test
    void shouldRejectEndDateBeforeOrEqualToStartDate() {

        LocalDate date = LocalDate.of(2026, 1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateYearFraction(
                        date,
                        date,
                        DayCountConvention.ACT_365_FIXED
                ));

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateYearFraction(
                        date,
                        date.minusDays(1),
                        DayCountConvention.ACT_365_FIXED
                ));
    }

    @Test
    void shouldRejectNullConvention() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateYearFraction(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 7, 1),
                        null
                ));
    }
}
