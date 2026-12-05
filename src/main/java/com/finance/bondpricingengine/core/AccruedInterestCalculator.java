
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class AccruedInterestCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public BigDecimal calculateAccruedInterest(Bond bond) {
        return calculateAccruedInterest(bond, 0);
    }

    public BigDecimal calculateAccruedInterest(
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

        LocalDate issueDate = bond.getIssueDate();
        LocalDate valuationDate = bond.getValuationDate();
        LocalDate maturityDate = bond.getMaturityDate();

        if (valuationDate.equals(issueDate)) {
            return BigDecimal.ZERO.setScale(2);
        }

        int monthsBetweenPayments =
                12 / bond.getPaymentsPerYear();

        LocalDate previousCouponDate = issueDate;

        LocalDate nextCouponDate =
                issueDate.plusMonths(monthsBetweenPayments);

        // Find the coupon period containing the valuation date.
        while (!nextCouponDate.isAfter(valuationDate)) {

            previousCouponDate = nextCouponDate;

            nextCouponDate =
                    nextCouponDate.plusMonths(monthsBetweenPayments);
        }

        if (nextCouponDate.isAfter(maturityDate)) {
            throw new IllegalArgumentException(
                    "Unable to determine the next coupon date"
            );
        }

        // No accrued interest exactly on a coupon date.
        if (valuationDate.equals(previousCouponDate)) {
            return BigDecimal.ZERO.setScale(2);
        }

        long couponPeriodDays = ChronoUnit.DAYS.between(
                previousCouponDate,
                nextCouponDate
        );

        if (exCouponDays >= couponPeriodDays) {
            throw new IllegalArgumentException(
                    "Ex-coupon days must be shorter than the coupon period"
            );
        }

        BigDecimal accruedYearFraction =
                dayCountCalculator.calculateYearFraction(
                        previousCouponDate,
                        valuationDate,
                        bond.getDayCountConvention()
                );

        BigDecimal accruedInterest = bond.getFaceValue()
                .multiply(bond.getAnnualCouponRate(), MC)
                .multiply(accruedYearFraction, MC);

        if (exCouponDays > 0) {

            LocalDate exCouponDate =
                    nextCouponDate.minusDays(exCouponDays);

            // During the ex-coupon period, subtract the full coupon.
            if (!valuationDate.isBefore(exCouponDate)) {

                BigDecimal fullCouponYearFraction =
                        dayCountCalculator.calculateYearFraction(
                                previousCouponDate,
                                nextCouponDate,
                                bond.getDayCountConvention()
                        );

                BigDecimal fullCouponAmount = bond.getFaceValue()
                        .multiply(bond.getAnnualCouponRate(), MC)
                        .multiply(fullCouponYearFraction, MC)
                        .setScale(2, RoundingMode.HALF_UP);

                accruedInterest = accruedInterest.subtract(
                        fullCouponAmount,
                        MC
                );
            }
        }

        return accruedInterest.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }
}
