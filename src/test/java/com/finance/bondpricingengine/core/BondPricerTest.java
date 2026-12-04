package com.finance.bondpricingengine.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPricerTest {

    private final BondPricer bondPricer = new BondPricer();

    private final CashFlowGenerator generator = new CashFlowGenerator();

    private final BigDecimal FACE_VALUE = new BigDecimal("10000");
    private final BigDecimal COUPON_RATE = new BigDecimal("0.10");

    private final LocalDate ISSUE_DATE = LocalDate.of(2026, 1, 1);
    private final LocalDate MATURITY_DATE = LocalDate.of(2028, 1, 1);

    private List<CashFlow> generateSemiannualCashFlows() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        return generator.generateCashFlows(bond);
    }

    @Test
    void shouldCalculateCorrectBondPrice() {

        List<CashFlow> cashFlows = generateSemiannualCashFlows();

        BigDecimal price = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("0.12"),
                2
        );

        assertEquals(new BigDecimal("9653.49"), price);
    }

    @Test
    void shouldReturnSumOfCashFlowsWhenMarketYieldIsZero() {

        List<CashFlow> cashFlows = generateSemiannualCashFlows();

        BigDecimal price = bondPricer.calculatePrice(
                cashFlows,
                BigDecimal.ZERO,
                2
        );

        assertEquals(new BigDecimal("12000.00"), price);
    }

    @Test
    void shouldDecreaseBondPriceWhenMarketYieldIncreases() {

        List<CashFlow> cashFlows = generateSemiannualCashFlows();

        BigDecimal priceAt10Percent = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("0.10"),
                2
        );

        BigDecimal priceAt12Percent = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("0.12"),
                2
        );

        assertTrue(priceAt12Percent.compareTo(priceAt10Percent) < 0);
    }

    @Test
    void shouldIncreaseBondPriceWhenMarketYieldDecreases() {

        List<CashFlow> cashFlows = generateSemiannualCashFlows();

        BigDecimal priceAt8Percent = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("0.08"),
                2
        );

        BigDecimal priceAt12Percent = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("0.12"),
                2
        );

        assertTrue(priceAt8Percent.compareTo(priceAt12Percent) > 0);
    }

    @Test
    void shouldAcceptNegativeMarketYield() {

        List<CashFlow> cashFlows = generateSemiannualCashFlows();

        BigDecimal price = bondPricer.calculatePrice(
                cashFlows,
                new BigDecimal("-0.05"),
                2
        );

        assertTrue(price.compareTo(new BigDecimal("12000")) > 0);
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        assertThrows(IllegalArgumentException.class, () ->
                bondPricer.calculatePrice(
                        List.of(),
                        new BigDecimal("0.12"),
                        2
                )
        );
    }

    @Test
    void shouldRejectNullCashFlows() {

        assertThrows(IllegalArgumentException.class, () ->
                bondPricer.calculatePrice(
                        null,
                        new BigDecimal("0.12"),
                        2
                )
        );
    }

    @Test
    void shouldRejectUnsupportedPaymentFrequency() {

        assertThrows(IllegalArgumentException.class, () ->
                bondPricer.calculatePrice(
                        generateSemiannualCashFlows(),
                        new BigDecimal("0.12"),
                        3
                )
        );
    }

    @Test
    void shouldRejectMarketYieldThatMakesDiscountBaseNonPositive() {

        assertThrows(IllegalArgumentException.class, () ->
                bondPricer.calculatePrice(
                        generateSemiannualCashFlows(),
                        new BigDecimal("-2.00"),
                        2
                )
        );
    }
}