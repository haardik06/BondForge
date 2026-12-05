
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CouponCalculatorTest {

    private final CouponCalculator couponCalculator =
            new CouponCalculator();

    @Test
    void shouldCalculateCouponCorrectly() {

        BigDecimal result = couponCalculator.calculateCoupon(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                new BigDecimal("0.5")
        );

        assertEquals(
                new BigDecimal("500.00"),
                result
        );
    }

    @Test
    void shouldCalculateCouponForDifferentYearFraction() {

        BigDecimal result = couponCalculator.calculateCoupon(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                new BigDecimal("0.25")
        );

        assertEquals(
                new BigDecimal("250.00"),
                result
        );
    }

    @Test
    void shouldRejectNullFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> couponCalculator.calculateCoupon(
                        null,
                        new BigDecimal("0.10"),
                        new BigDecimal("0.5")
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> couponCalculator.calculateCoupon(
                        new BigDecimal("10000"),
                        new BigDecimal("-0.10"),
                        new BigDecimal("0.5")
                )
        );
    }

    @Test
    void shouldRejectZeroYearFraction() {

        assertThrows(
                IllegalArgumentException.class,
                () -> couponCalculator.calculateCoupon(
                        new BigDecimal("10000"),
                        new BigDecimal("0.10"),
                        BigDecimal.ZERO
                )
        );
    }
}
