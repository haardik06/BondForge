package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CashFlowGenerator {

    private final CouponCalculator couponCalculator = new CouponCalculator();

    public List<CashFlow> generateCashFlows(Bond bond) {

        if (bond == null) {
            throw new IllegalArgumentException("Bond cannot be null");
        }

        BigDecimal faceValue = bond.getFaceValue();
        BigDecimal annualCouponRate = bond.getAnnualCouponRate();
        int paymentsPerYear = bond.getPaymentsPerYear();

        LocalDate issueDate = bond.getIssueDate();
        LocalDate maturityDate = bond.getMaturityDate();

        BigDecimal couponAmount = couponCalculator.calculateCoupon(
                faceValue,
                annualCouponRate,
                paymentsPerYear
        );

        int monthsBetweenPayments = 12 / paymentsPerYear;

        List<CashFlow> cashFlows = new ArrayList<>();

        LocalDate paymentDate = issueDate.plusMonths(monthsBetweenPayments);

        while (!paymentDate.isAfter(maturityDate)) {

            BigDecimal principalAmount = BigDecimal.ZERO;

            if (paymentDate.equals(maturityDate)) {
                principalAmount = faceValue;
            }

            CashFlow cashFlow = new CashFlow(
                    paymentDate,
                    couponAmount,
                    principalAmount
            );

            cashFlows.add(cashFlow);

            paymentDate = paymentDate.plusMonths(monthsBetweenPayments);
        }

        if (cashFlows.isEmpty() ||
                !cashFlows.get(cashFlows.size() - 1)
                        .getPaymentDate().equals(maturityDate)) {

            throw new IllegalArgumentException(
                    "Maturity date must align with the coupon payment schedule"
            );
        }

        return cashFlows;
    }
}