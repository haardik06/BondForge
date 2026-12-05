
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class AccruedInterestCalculatorTest {

    private final AccruedInterestCalculator calculator =
            new AccruedInterestCalculator();

    private Bond createBond(LocalDate valuationDate) {
        return new Bond(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                2,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                DayCountConvention.ACT_365_FIXED,
                valuationDate
        );
    }

    @Test
    void shouldCalculateAccruedInterestBeforeExCouponDate() {

        Bond bond = createBond(
                LocalDate.of(2026, 6, 20)
        );

        BigDecimal result =
                calculator.calculateAccruedInterest(bond, 10);

        assertEquals(
                new BigDecimal("465.75"),
                result
        );
    }

    @Test
    void shouldCalculateNegativeAccruedInterestDuringExCouponPeriod() {

        Bond bond = createBond(
                LocalDate.of(2026, 6, 21)
        );

        BigDecimal result =
                calculator.calculateAccruedInterest(bond, 10);

        assertEquals(
                new BigDecimal("-27.40"),
                result
        );
    }

    @Test
    void shouldReturnZeroAccruedInterestOnCouponDate() {

        Bond bond = createBond(
                LocalDate.of(2026, 7, 1)
        );

        BigDecimal result =
                calculator.calculateAccruedInterest(bond, 10);

        assertEquals(
                new BigDecimal("0.00"),
                result
        );
    }

    @Test
    void shouldReturnZeroOnIssueDate() {

        Bond bond = createBond(
                LocalDate.of(2026, 1, 1)
        );

        BigDecimal result =
                calculator.calculateAccruedInterest(bond, 10);

        assertEquals(
                new BigDecimal("0.00"),
                result
        );
    }

    @Test
    void shouldRejectNegativeExCouponDays() {

        Bond bond = createBond(
                LocalDate.of(2026, 6, 20)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateAccruedInterest(bond, -1)
        );
    }

    @Test
    void shouldRejectExCouponPeriodLongerThanCouponPeriod() {

        Bond bond = createBond(
                LocalDate.of(2026, 6, 20)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateAccruedInterest(bond, 181)
        );
    }
}
