package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CashFlowGenerator {

    private final CouponCalculator couponCalculator =
            new CouponCalculator();

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public List<CashFlow> generateCashFlows(Bond bond) {
        return generateCashFlows(bond, 0);
    }

    public List<CashFlow> generateCashFlows(
            Bond bond,
            int exCouponDays
    ) {

        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        if (exCouponDays < 0) {
            throw new IllegalArgumentException(
                    "Ex-coupon days cannot be negative"
            );
        }

        BigDecimal faceValue = bond.getFaceValue();
        BigDecimal annualCouponRate = bond.getAnnualCouponRate();

        int paymentsPerYear = bond.getPaymentsPerYear();

        LocalDate issueDate = bond.getIssueDate();
        LocalDate maturityDate = bond.getMaturityDate();
        LocalDate valuationDate = bond.getValuationDate();

        DayCountConvention convention =
                bond.getDayCountConvention();

        int monthsBetweenPayments = 12 / paymentsPerYear;

        List<CashFlow> cashFlows = new ArrayList<>();

        LocalDate accrualStartDate = issueDate;

        LocalDate paymentDate =
                issueDate.plusMonths(monthsBetweenPayments);

        boolean maturityReached = false;

        while (!paymentDate.isAfter(maturityDate)) {

            BigDecimal yearFraction =
                    dayCountCalculator.calculateYearFraction(
                            accrualStartDate,
                            paymentDate,
                            convention
                    );

            BigDecimal couponAmount =
                    couponCalculator.calculateCoupon(
                            faceValue,
                            annualCouponRate,
                            yearFraction
                    );

            long couponPeriodDays = ChronoUnit.DAYS.between(
                    accrualStartDate,
                    paymentDate
            );

            if (exCouponDays >= couponPeriodDays) {
                throw new IllegalArgumentException(
                        "Ex-coupon days must be shorter than the coupon period"
                );
            }

            BigDecimal principalAmount = BigDecimal.ZERO;

            if (paymentDate.equals(maturityDate)) {
                principalAmount = faceValue;
                maturityReached = true;
            }

            if (paymentDate.isAfter(valuationDate)) {

                LocalDate exCouponDate =
                        paymentDate.minusDays(exCouponDays);

                if (exCouponDays > 0 &&
                        !valuationDate.isBefore(exCouponDate)) {

                    couponAmount = BigDecimal.ZERO;
                }

                CashFlow cashFlow = new CashFlow(
                        paymentDate,
                        couponAmount,
                        principalAmount
                );

                cashFlows.add(cashFlow);
            }

            accrualStartDate = paymentDate;

            paymentDate =
                    paymentDate.plusMonths(monthsBetweenPayments);
        }

        if (!maturityReached) {
            throw new IllegalArgumentException(
                    "Maturity date must align with the coupon payment schedule"
            );
        }

        return cashFlows;
    }
}
