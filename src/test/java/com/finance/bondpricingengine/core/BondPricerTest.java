
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BondPricerTest {

    private final BondPricer bondPricer = new BondPricer();

    private final BigDecimal FACE_VALUE =
            new BigDecimal("10000");

    private final BigDecimal COUPON_RATE =
            new BigDecimal("0.10");

    private final LocalDate ISSUE_DATE =
            LocalDate.of(2026, 1, 1);

    private final LocalDate MATURITY_DATE =
            LocalDate.of(2028, 1, 1);

    private Bond createBond() {
        return new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );
    }

    private List<CashFlow> generateCashFlows(Bond bond) {
        return new CashFlowGenerator().generateCashFlows(bond);
    }

    @Test
    void shouldCalculateCorrectBondPrice() {

        Bond bond = createBond();

        BigDecimal price = bondPricer.calculatePrice(
                bond,
                generateCashFlows(bond),
                new BigDecimal("0.12")
        );

        assertEquals(new BigDecimal("9653.50"), price);
    }

    @Test
    void shouldReturnSumOfCashFlowsWhenMarketYieldIsZero() {

        Bond bond = createBond();

        BigDecimal price = bondPricer.calculatePrice(
                bond,
                generateCashFlows(bond),
                BigDecimal.ZERO
        );

        assertEquals(new BigDecimal("12000.00"), price);
    }

    @Test
    void shouldIncreaseBondPriceWhenMarketYieldDecreases() {

        Bond bond = createBond();

        BigDecimal priceAt8Percent = bondPricer.calculatePrice(
                bond,
                generateCashFlows(bond),
                new BigDecimal("0.08")
        );

        BigDecimal priceAt12Percent = bondPricer.calculatePrice(
                bond,
                generateCashFlows(bond),
                new BigDecimal("0.12")
        );

        assertTrue(
                priceAt8Percent.compareTo(priceAt12Percent) > 0
        );
    }

    @Test
    void shouldAcceptNegativeMarketYield() {

        Bond bond = createBond();

        BigDecimal price = bondPricer.calculatePrice(
                bond,
                generateCashFlows(bond),
                new BigDecimal("-0.05")
        );

        assertTrue(
                price.compareTo(new BigDecimal("12000.00")) > 0
        );
    }

    @Test
    void shouldRejectNullBond() {

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        null,
                        List.of(new CashFlow(
                                LocalDate.of(2026, 7, 1),
                                new BigDecimal("500"),
                                BigDecimal.ZERO
                        )),
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectNullMarketYield() {

        Bond bond = createBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        generateCashFlows(bond),
                        null
                )
        );
    }

    @Test
    void shouldRejectNullCashFlows() {

        Bond bond = createBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        null,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        Bond bond = createBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        List.of(),
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectNonPositiveDiscountBase() {

        Bond bond = createBond();

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        generateCashFlows(bond),
                        new BigDecimal("-2.00")
                )
        );
    }

    @Test
    void shouldRejectNullCashFlowEntry() {

        Bond bond = createBond();

        List<CashFlow> cashFlows =
                Arrays.asList((CashFlow) null);

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        cashFlows,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectCashFlowWithNullPaymentDate() {

        Bond bond = createBond();

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        null,
                        new BigDecimal("500"),
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        cashFlows,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectPaymentDateEqualToValuationDate() {

        Bond bond = createBond();

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        ISSUE_DATE,
                        new BigDecimal("500"),
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        cashFlows,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectUnorderedPaymentDates() {

        Bond bond = createBond();

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("500"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2026, 6, 1),
                        new BigDecimal("500"),
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> bondPricer.calculatePrice(
                        bond,
                        cashFlows,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldProduceDifferentPricesForDifferentDayCountConventions() {

        Bond act365Bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED
        );

        Bond act360Bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_360
        );

        BigDecimal act365Price = bondPricer.calculatePrice(
                act365Bond,
                generateCashFlows(act365Bond),
                new BigDecimal("0.12")
        );

        BigDecimal act360Price = bondPricer.calculatePrice(
                act360Bond,
                generateCashFlows(act360Bond),
                new BigDecimal("0.12")
        );

        assertTrue(
                act365Price.compareTo(act360Price) != 0
        );
    }

    @Test
    void shouldCalculatePriceUsingFractionalDiscountExponent() {

        Bond bond = new Bond(
                new BigDecimal("10000"),
                new BigDecimal("0.10"),
                2,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("1000"),
                        BigDecimal.ZERO
                )
        );

        BigDecimal price = bondPricer.calculatePrice(
                bond,
                cashFlows,
                new BigDecimal("0.12")
        );

        assertEquals(new BigDecimal("943.85"), price);
    }

    @Test
    void shouldCalculateFractionalPowerWithHighPrecision() {

        BigDecimal base = new BigDecimal("1.06");

        BigDecimal exponent = new BigDecimal(
                "0.9917808219178082191780821917808219"
        );

        BigDecimal expected = new BigDecimal(
                "1.059492463660518147249802411316857"
        );

        BigDecimal actual =
                bondPricer.calculateFractionalPower(
                        base,
                        exponent
                );

        BigDecimal difference = actual
                .subtract(expected)
                .abs();

        assertTrue(
                difference.compareTo(new BigDecimal("1E-33")) < 0,
                "Fractional power calculation should maintain high precision"
        );
    }

    // Valuation date tests

    @Test
    void shouldExcludeCashFlowsAlreadyPaidBeforeValuationDate() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 7, 15)
        );

        List<CashFlow> cashFlows = generateCashFlows(bond);

        assertEquals(3, cashFlows.size());

        assertEquals(
                LocalDate.of(2027, 1, 1),
                cashFlows.get(0).getPaymentDate()
        );

        assertEquals(
                LocalDate.of(2028, 1, 1),
                cashFlows.get(2).getPaymentDate()
        );
    }

    @Test
    void shouldCalculatePriceFromValuationDate() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 7, 15)
        );

        List<CashFlow> cashFlows = generateCashFlows(bond);

        BigDecimal price = bondPricer.calculatePrice(
                bond,
                cashFlows,
                new BigDecimal("0.12")
        );

        assertTrue(
                price.compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Test
    void shouldRejectValuationDateBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        FACE_VALUE,
                        COUPON_RATE,
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE,
                        DayCountConvention.ACT_365_FIXED,
                        LocalDate.of(2025, 12, 1)
                )
        );
    }

    @Test
    void shouldRejectValuationDateOnMaturityDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        FACE_VALUE,
                        COUPON_RATE,
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE,
                        DayCountConvention.ACT_365_FIXED,
                        MATURITY_DATE
                )
        );
    }
}
