package com.finance.bondpricingengine.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingServiceTest {

    private final BondPricingService pricingService = new BondPricingService();

    private final BigDecimal FACE_VALUE = new BigDecimal("10000");
    private final BigDecimal COUPON_RATE = new BigDecimal("0.10");

    private final LocalDate ISSUE_DATE = LocalDate.of(2026, 1, 1);
    private final LocalDate MATURITY_DATE = LocalDate.of(2028, 1, 1);

    private Bond createBond() {
        return new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );
    }

    @Test
    void shouldCalculateCorrectBondPrice() {

        Bond bond = createBond();

        BigDecimal price = pricingService.calculateBondPrice(
                bond,
                new BigDecimal("0.12")
        );

        assertEquals(new BigDecimal("9653.49"), price);
    }

    @Test
    void shouldReturnSumOfCashFlowsWhenMarketYieldIsZero() {

        Bond bond = createBond();

        BigDecimal price = pricingService.calculateBondPrice(
                bond,
                BigDecimal.ZERO
        );

        assertEquals(new BigDecimal("12000.00"), price);
    }

    @Test
    void shouldIncreaseBondPriceWhenMarketYieldDecreases() {

        Bond bond = createBond();

        BigDecimal priceAt8Percent = pricingService.calculateBondPrice(
                bond,
                new BigDecimal("0.08")
        );

        BigDecimal priceAt12Percent = pricingService.calculateBondPrice(
                bond,
                new BigDecimal("0.12")
        );

        assertTrue(priceAt8Percent.compareTo(priceAt12Percent) > 0);
    }

    @Test
    void shouldAcceptNegativeMarketYield() {

        Bond bond = createBond();

        BigDecimal price = pricingService.calculateBondPrice(
                bond,
                new BigDecimal("-0.05")
        );

        assertTrue(price.compareTo(new BigDecimal("12000")) > 0);
    }

    @Test
    void shouldRejectNullBond() {

        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculateBondPrice(
                        null,
                        new BigDecimal("0.12")
                )
        );
    }

    @Test
    void shouldRejectMarketYieldThatMakesDiscountBaseNonPositive() {

        Bond bond = createBond();

        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculateBondPrice(
                        bond,
                        new BigDecimal("-2.00")
                )
        );
    }
}