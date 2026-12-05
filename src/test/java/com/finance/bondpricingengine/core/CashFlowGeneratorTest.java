
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CashFlowGeneratorTest {

    private final CashFlowGenerator generator =
            new CashFlowGenerator();

    private static final BigDecimal FACE_VALUE =
            new BigDecimal("10000");

    private static final BigDecimal COUPON_RATE =
            new BigDecimal("0.10");

    private static final LocalDate ISSUE_DATE =
            LocalDate.of(2026, 1, 1);

    private static final LocalDate MATURITY_DATE =
            LocalDate.of(2028, 1, 1);

    private Bond createBond(
            BigDecimal faceValue,
            BigDecimal couponRate,
            int paymentsPerYear,
            LocalDate issueDate,
            LocalDate maturityDate
    ) {
        return new Bond(
                faceValue,
                couponRate,
                paymentsPerYear,
                issueDate,
                maturityDate
        );
    }

    @Test
    void shouldGenerateCorrectNumberOfCashFlows() {

        Bond bond = createBond(
                FACE_VALUE, COUPON_RATE, 2,
                ISSUE_DATE, MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(4, cashFlows.size());
    }

    @Test
    void shouldGenerateCorrectSemiannualPaymentDates() {

        Bond bond = createBond(
                FACE_VALUE, COUPON_RATE, 2,
                ISSUE_DATE, MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(LocalDate.of(2026, 7, 1),
                cashFlows.get(0).getPaymentDate());

        assertEquals(LocalDate.of(2027, 1, 1),
                cashFlows.get(1).getPaymentDate());

        assertEquals(LocalDate.of(2027, 7, 1),
                cashFlows.get(2).getPaymentDate());

        assertEquals(LocalDate.of(2028, 1, 1),
                cashFlows.get(3).getPaymentDate());
    }

    @Test
    void shouldCalculateCorrectCouponAmountForEachCashFlow() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(4, cashFlows.size());

        assertEquals(
                new BigDecimal("495.89"),
                cashFlows.get(0).getCouponAmount()
        );

        assertEquals(
                new BigDecimal("504.11"),
                cashFlows.get(1).getCouponAmount()
        );

        assertEquals(
                new BigDecimal("495.89"),
                cashFlows.get(2).getCouponAmount()
        );

        assertEquals(
                new BigDecimal("504.11"),
                cashFlows.get(3).getCouponAmount()
        );
    }

    @Test
    void shouldGenerateCorrectPrincipalAtMaturity() {

        Bond bond = createBond(
                FACE_VALUE, COUPON_RATE, 2,
                ISSUE_DATE, MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(
                FACE_VALUE,
                cashFlows.get(3).getPrincipalAmount()
        );
    }

    @Test
    void shouldNotRepayPrincipalBeforeMaturity() {

        Bond bond = createBond(
                FACE_VALUE, COUPON_RATE, 2,
                ISSUE_DATE, MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        for (int i = 0; i < cashFlows.size() - 1; i++) {
            assertEquals(
                    BigDecimal.ZERO,
                    cashFlows.get(i).getPrincipalAmount()
            );
        }
    }

    @Test
    void shouldGenerateCorrectTotalAmountAtMaturity() {

        Bond bond = createBond(
                FACE_VALUE, COUPON_RATE, 2,
                ISSUE_DATE, MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        CashFlow finalCashFlow =
                cashFlows.get(cashFlows.size() - 1);

        assertEquals(
                new BigDecimal("10504.11"),
                finalCashFlow.getTotalAmount()
        );
    }

    @Test
    void shouldGenerateCorrectQuarterlyCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                4,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(8, cashFlows.size());

        assertEquals(
                MATURITY_DATE,
                cashFlows.get(7).getPaymentDate()
        );
    }

    @Test
    void shouldGenerateCorrectMonthlyCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                12,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(24, cashFlows.size());

        assertEquals(
                MATURITY_DATE,
                cashFlows.get(23).getPaymentDate()
        );
    }

    @Test
    void shouldGenerateCorrectAnnualCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                1,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(2, cashFlows.size());
    }

    @Test
    void shouldRejectNullBond() {

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generateCashFlows(null)
        );
    }

    @Test
    void shouldRejectNullIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        COUPON_RATE,
                        2,
                        null,
                        MATURITY_DATE
                )
        );
    }

    @Test
    void shouldRejectNullMaturityDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        COUPON_RATE,
                        2,
                        ISSUE_DATE,
                        null
                )
        );
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        COUPON_RATE,
                        2,
                        MATURITY_DATE,
                        ISSUE_DATE
                )
        );
    }

    @Test
    void shouldRejectUnsupportedPaymentFrequency() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        COUPON_RATE,
                        3,
                        ISSUE_DATE,
                        MATURITY_DATE
                )
        );
    }

    @Test
    void shouldRejectMaturityNotAlignedWithPaymentSchedule() {

        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    Bond bond = createBond(
                            FACE_VALUE,
                            COUPON_RATE,
                            2,
                            ISSUE_DATE,
                            LocalDate.of(2026, 10, 1)
                    );

                    generator.generateCashFlows(bond);
                }
        );
    }

    @Test
    void shouldAllowZeroCouponRate() {

        Bond bond = createBond(
                FACE_VALUE,
                BigDecimal.ZERO,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond);

        assertEquals(4, cashFlows.size());

        for (CashFlow cashFlow : cashFlows) {
            assertEquals(
                    BigDecimal.ZERO.setScale(2),
                    cashFlow.getCouponAmount()
            );
        }
    }

    @Test
    void shouldRejectNullFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        null,
                        COUPON_RATE,
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE
                )
        );
    }

    @Test
    void shouldRejectNullCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        null,
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE
                )
        );
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        new BigDecimal("-10000"),
                        COUPON_RATE,
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> createBond(
                        FACE_VALUE,
                        new BigDecimal("-0.10"),
                        2,
                        ISSUE_DATE,
                        MATURITY_DATE
                )
        );
    }

    // ---------------- EX-COUPON TESTS ----------------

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

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond, 10);

        assertEquals(
        0,
        cashFlows.get(0).getCouponAmount()
                .compareTo(BigDecimal.ZERO)
);

        assertEquals(
                LocalDate.of(2026, 7, 1),
                cashFlows.get(0).getPaymentDate()
        );
    }

    @Test
    void shouldPreserveCouponBeforeExCouponDate() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2026, 6, 20)
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond, 10);

        assertEquals(
                new BigDecimal("495.89"),
                cashFlows.get(0).getCouponAmount()
        );
    }

    @Test
    void shouldPreservePrincipalDuringExCouponPeriodAtMaturity() {

        Bond bond = new Bond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE,
                DayCountConvention.ACT_365_FIXED,
                LocalDate.of(2027, 12, 25)
        );

        List<CashFlow> cashFlows =
                generator.generateCashFlows(bond, 10);

        CashFlow finalCashFlow =
                cashFlows.get(cashFlows.size() - 1);

        assertEquals(
        0,
        finalCashFlow.getCouponAmount()
                .compareTo(BigDecimal.ZERO)
);

        assertEquals(
                FACE_VALUE,
                finalCashFlow.getPrincipalAmount()
        );
    }

    @Test
    void shouldRejectNegativeExCouponDays() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generateCashFlows(bond, -1)
        );
    }

    @Test
    void shouldRejectExCouponDaysEqualToCouponPeriod() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generateCashFlows(bond, 181)
        );
    }
}
