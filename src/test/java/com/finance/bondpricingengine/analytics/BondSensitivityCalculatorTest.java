
package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.CashFlow;
import com.finance.bondpricingengine.core.DayCountConvention;

class BondSensitivityCalculatorTest {

    private BondSensitivityCalculator calculator;

    private final LocalDate valuationDate =
            LocalDate.of(2026, 1, 1);

    @BeforeEach
    void setUp() {
        calculator = new BondSensitivityCalculator();
    }

    private Bond createBond(
            BigDecimal couponRate,
            int frequency,
            LocalDate maturityDate
    ) {
        return new Bond(
                new BigDecimal("1000"),
                couponRate,
                frequency,
                valuationDate,
                maturityDate,
                DayCountConvention.ACT_365_FIXED,
                valuationDate
        );
    }

    @Test
    void shouldCalculateSensitivityForOneYearZeroCouponBond() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        BondSensitivityResult result = calculator.calculate(
                bond,
                cashFlows,
                new BigDecimal("0.10")
        );

        assertEquals(
                new BigDecimal("1.00000000"),
                result.getMacaulayDuration()
        );

        assertEquals(
                new BigDecimal("0.90909091"),
                result.getModifiedDuration()
        );

        assertEquals(
                new BigDecimal("1.65289256"),
                result.getConvexity()
        );
    }

    @Test
    void shouldCalculateSensitivityForCouponBearingBond() {

        LocalDate maturityDate = LocalDate.of(2028, 1, 1);

        Bond bond = createBond(
                new BigDecimal("0.08"),
                1,
                maturityDate
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("80"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        maturityDate,
                        new BigDecimal("80"),
                        new BigDecimal("1000")
                )
        );

        BondSensitivityResult result = calculator.calculate(
                bond,
                cashFlows,
                new BigDecimal("0.10")
        );

        assertTrue(
                result.getMacaulayDuration().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getModifiedDuration().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getConvexity().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getMacaulayDuration().compareTo(
                        new BigDecimal("2")
                ) < 0
        );
    }

    @Test
    void shouldCalculateSensitivityForSemiAnnualBond() {

        LocalDate maturityDate = LocalDate.of(2027, 1, 1);

        Bond bond = createBond(
                new BigDecimal("0.08"),
                2,
                maturityDate
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("40"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        maturityDate,
                        new BigDecimal("40"),
                        new BigDecimal("1000")
                )
        );

        BondSensitivityResult result = calculator.calculate(
                bond,
                cashFlows,
                new BigDecimal("0.10")
        );

        assertTrue(
                result.getMacaulayDuration().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getModifiedDuration().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getConvexity().compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Test
    void shouldSupportNegativeYieldWhenDiscountBaseIsPositive() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        BondSensitivityResult result = calculator.calculate(
                bond,
                cashFlows,
                new BigDecimal("-0.05")
        );

        assertTrue(
                result.getModifiedDuration().compareTo(BigDecimal.ZERO) > 0
        );

        assertTrue(
                result.getConvexity().compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Test
    void shouldRejectNullBond() {

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        null,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectNullCashFlows() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        null,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        List.of(),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectNullYield() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        null
                )
        );
    }

    @Test
    void shouldRejectNullCashFlowEntry() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows =
                java.util.Arrays.asList((CashFlow) null);

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectUnsortedCashFlowDates() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2028, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 7, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("500")
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("500")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectDuplicatePaymentDates() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2028, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("500")
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("500")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectCashFlowOnValuationDate() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        valuationDate,
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectNonPositiveDiscountBase() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("1000")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("-1.00")
                )
        );
    }

    @Test
    void shouldRejectZeroTotalPresentValue() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectNegativeTotalPresentValue() {

        Bond bond = createBond(
                BigDecimal.ZERO,
                1,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        new BigDecimal("-1000")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        bond,
                        cashFlows,
                        new BigDecimal("0.10")
                )
        );
    }
}
