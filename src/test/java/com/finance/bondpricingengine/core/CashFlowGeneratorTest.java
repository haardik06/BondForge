package com.finance.bondpricingengine.core;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowGeneratorTest {

    private final CashFlowGenerator generator = new CashFlowGenerator();

    private final BigDecimal FACE_VALUE = new BigDecimal("10000");
    private final BigDecimal COUPON_RATE = new BigDecimal("0.10");

    private final LocalDate ISSUE_DATE = LocalDate.of(2026, 1, 1);
    private final LocalDate MATURITY_DATE = LocalDate.of(2028, 1, 1);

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
    void shouldGenerateSemiannualCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        assertEquals(4, cashFlows.size());

        assertEquals(
                LocalDate.of(2026, 7, 1),
                cashFlows.get(0).getPaymentDate()
        );

        assertEquals(
                LocalDate.of(2028, 1, 1),
                cashFlows.get(3).getPaymentDate()
        );
    }

    @Test
    void shouldGenerateQuarterlyCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                4,
                ISSUE_DATE,
                LocalDate.of(2027, 1, 1)
        );

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        assertEquals(4, cashFlows.size());

        assertEquals(
                LocalDate.of(2026, 4, 1),
                cashFlows.get(0).getPaymentDate()
        );

        assertEquals(
                LocalDate.of(2027, 1, 1),
                cashFlows.get(3).getPaymentDate()
        );
    }

    @Test
    void shouldGenerateMonthlyCashFlows() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                12,
                ISSUE_DATE,
                LocalDate.of(2026, 4, 1)
        );

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        assertEquals(3, cashFlows.size());

        assertEquals(
                LocalDate.of(2026, 2, 1),
                cashFlows.get(0).getPaymentDate()
        );

        assertEquals(
                LocalDate.of(2026, 4, 1),
                cashFlows.get(2).getPaymentDate()
        );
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

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        BigDecimal expectedCoupon = new BigDecimal("500.00");

        for (CashFlow cashFlow : cashFlows) {
            assertEquals(expectedCoupon, cashFlow.getCouponAmount());
        }
    }

    @Test
    void shouldRepayPrincipalOnlyAtMaturity() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        for (int i = 0; i < cashFlows.size(); i++) {

            BigDecimal expectedPrincipal = BigDecimal.ZERO;

            if (i == cashFlows.size() - 1) {
                expectedPrincipal = FACE_VALUE;
            }

            assertEquals(
                    expectedPrincipal,
                    cashFlows.get(i).getPrincipalAmount()
            );
        }
    }

    @Test
    void shouldGenerateCorrectTotalAmountAtMaturity() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                MATURITY_DATE
        );

        List<CashFlow> cashFlows = generator.generateCashFlows(bond);

        CashFlow finalCashFlow = cashFlows.get(cashFlows.size() - 1);

        assertEquals(
                new BigDecimal("10500.00"),
                finalCashFlow.getTotalAmount()
        );
    }

    @Test
    void shouldRejectMaturityDateNotAlignedWithPaymentSchedule() {

        Bond bond = createBond(
                FACE_VALUE,
                COUPON_RATE,
                2,
                ISSUE_DATE,
                LocalDate.of(2027, 12, 15)
        );

        assertThrows(IllegalArgumentException.class, () ->
                generator.generateCashFlows(bond)
        );
    }

    @Test
    void shouldRejectNullBond() {

        assertThrows(IllegalArgumentException.class, () ->
                generator.generateCashFlows(null)
        );
    }
}