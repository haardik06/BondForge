package com.finance.bondpricingengine.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondTest {

    @Test
    void shouldCreateBondWithValidInputs() {

        Bond bond = new Bond(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                2,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        assertNotNull(bond);
        assertEquals(new BigDecimal("10000"), bond.getFaceValue());
        assertEquals(new BigDecimal("0.10"), bond.getAnnualCouponRate());
        assertEquals(2, bond.getPaymentsPerYear());
        assertEquals(LocalDate.of(2026, 1, 1), bond.getIssueDate());
        assertEquals(LocalDate.of(2028, 1, 1), bond.getMaturityDate());
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("-10000"),
                        new BigDecimal("0.10"),
                        2,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2028, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("10000"),
                        new BigDecimal("-0.10"),
                        2,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2028, 1, 1)
                )
        );
    }

    @Test
    void shouldAllowZeroCouponRate() {

        Bond bond = new Bond(
                new BigDecimal("10000"),
                BigDecimal.ZERO,
                2,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1)
        );

        assertEquals(BigDecimal.ZERO, bond.getAnnualCouponRate());
    }

    @Test
    void shouldRejectUnsupportedPaymentFrequency() {

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("10000"),
                        new BigDecimal("0.10"),
                        3,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2028, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullIssueDate() {

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("10000"),
                        new BigDecimal("0.10"),
                        2,
                        null,
                        LocalDate.of(2028, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {

        assertThrows(IllegalArgumentException.class, () ->
                new Bond(
                        new BigDecimal("10000"),
                        new BigDecimal("0.10"),
                        2,
                        LocalDate.of(2028, 1, 1),
                        LocalDate.of(2026, 1, 1)
                )
        );
    }
}