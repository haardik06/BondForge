
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BondPricingServiceTest {

    private final BondPricingService pricingService =
            new BondPricingService();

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

    // Existing tests

    @Test
    void shouldCalculateCorrectBondPrice() {

        Bond bond = createBond();

        BigDecimal price = pricingService.calculateBondPrice(
                bond,
                new BigDecimal("0.12")
        );

        assertEquals(new BigDecimal("9653.50"), price);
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

        BigDecimal priceAt8Percent =
                pricingService.calculateBondPrice(
                        bond,
                        new BigDecimal("0.08")
                );

        BigDecimal priceAt12Percent =
                pricingService.calculateBondPrice(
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

        BigDecimal act365Price =
                pricingService.calculateBondPrice(
                        act365Bond,
                        new BigDecimal("0.12")
                );

        BigDecimal act360Price =
                pricingService.calculateBondPrice(
                        act360Bond,
                        new BigDecimal("0.12")
                );

        assertTrue(
                act365Price.compareTo(act360Price) != 0,
                "Different day-count conventions should produce different prices"
        );
    }

    // Clean price and accrued interest tests

    @Test
    void shouldCalculateCleanPriceAsDirtyPriceMinusAccruedInterest() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 4, 1)
        );

        BondPricingResult result = pricingService.priceBond(
                bond,
                new BigDecimal("0.12")
        );

        BigDecimal expectedCleanPrice = result.getDirtyPrice()
                .subtract(result.getAccruedInterest())
                .setScale(2);

        assertEquals(expectedCleanPrice, result.getCleanPrice());

        assertTrue(
                result.getAccruedInterest()
                        .compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Test
    void shouldReturnZeroAccruedInterestOnIssueDate() {

        Bond bond = createBond();

        BondPricingResult result = pricingService.priceBond(
                bond,
                new BigDecimal("0.12")
        );

        assertEquals(
                0,
                result.getAccruedInterest()
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldExcludeUpcomingCouponDuringExCouponPeriod() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 6, 25)
        );

        BondPricingResult result = pricingService.priceBond(
                bond,
                new BigDecimal("0.12"),
                10
        );

        CashFlow upcomingCoupon = result.getCashFlows()
                .stream()
                .filter(cashFlow ->
                        cashFlow.getPaymentDate().equals(
                                LocalDate.of(2026, 7, 1)
                        )
                )
                .findFirst()
                .orElseThrow();

        assertEquals(
                0,
                upcomingCoupon.getCouponAmount()
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectNegativeExCouponDays() {

        Bond bond = createBond();

        assertThrows(IllegalArgumentException.class, () ->
                pricingService.priceBond(
                        bond,
                        new BigDecimal("0.12"),
                        -1
                )
        );
    }

    @Test
    void shouldReturnDirtyPriceAccruedInterestAndCleanPrice() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 4, 1)
        );

        BondPricingResult result = pricingService.priceBond(
                bond,
                new BigDecimal("0.12"),
                0
        );

        assertNotNull(result.getDirtyPrice());
        assertNotNull(result.getAccruedInterest());
        assertNotNull(result.getCleanPrice());

        assertEquals(
                0,
                result.getDirtyPrice()
                        .subtract(result.getAccruedInterest())
                        .compareTo(result.getCleanPrice())
        );
    }

    // Market-data pricing test

    @Test
    void shouldCalculateBondPriceUsingMarketDataYieldCurve() {

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                valuationDate
        );

        MarketDataProvider testProvider = requestedDate -> {

            assertEquals(
                    valuationDate,
                    requestedDate,
                    "Provider should receive the bond valuation date"
            );

            return new YieldCurve(
                    requestedDate,
                    List.of(
                            new YieldCurvePoint(
                                    LocalDate.of(2026, 7, 1),
                                    new BigDecimal("0.04")
                            ),
                            new YieldCurvePoint(
                                    LocalDate.of(2028, 1, 1),
                                    new BigDecimal("0.05")
                            )
                    )
            );
        };

        BondPricingService marketDataService =
                new BondPricingService(testProvider);

        BondPricingResult result =
                marketDataService.priceBondUsingMarketData(bond);

        assertNotNull(result);
        assertNotNull(result.getDirtyPrice());
        assertNotNull(result.getAccruedInterest());
        assertNotNull(result.getCleanPrice());

        assertTrue(
                result.getDirtyPrice().compareTo(BigDecimal.ZERO) > 0
        );

        assertEquals(
                0,
                result.getDirtyPrice()
                        .subtract(result.getAccruedInterest())
                        .compareTo(result.getCleanPrice())
        );

        assertEquals(4, result.getCashFlows().size());
    }
}
