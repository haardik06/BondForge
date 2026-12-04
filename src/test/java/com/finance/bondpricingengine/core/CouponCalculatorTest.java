package com.finance.bondpricingengine.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CouponCalculatorTest {

    private final CouponCalculator calculator = new CouponCalculator();

    @Test
    void shouldCalculateSemiannualCoupon() {

        BigDecimal result = calculator.calculateCoupon(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                2
        );

        assertEquals(new BigDecimal("500.00"), result);
    }

    @Test
    void shouldCalculateQuarterlyCoupon() {

        BigDecimal result = calculator.calculateCoupon(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                4
        );

        assertEquals(new BigDecimal("250.00"), result);
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateCoupon(
                        new BigDecimal("-10000"),
                        new BigDecimal("0.10"),
                        2
                )
        );
    }

    @Test
    void shouldRejectZeroPaymentFrequency() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateCoupon(
                        new BigDecimal("10000"),
                        new BigDecimal("0.10"),
                        0
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateCoupon(
                        new BigDecimal("10000"),
                        new BigDecimal("-0.10"),
                        2
                )
        );
    }
}
