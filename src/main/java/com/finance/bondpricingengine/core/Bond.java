
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bond {

    private final BigDecimal faceValue;
    private final BigDecimal annualCouponRate;
    private final int paymentsPerYear;
    private final LocalDate issueDate;
    private final LocalDate maturityDate;
    private final DayCountConvention dayCountConvention;
    private final LocalDate valuationDate;

    // Backward-compatible constructor
    public Bond(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            int paymentsPerYear,
            LocalDate issueDate,
            LocalDate maturityDate
    ) {
        this(
                faceValue,
                annualCouponRate,
                paymentsPerYear,
                issueDate,
                maturityDate,
                DayCountConvention.ACT_365_FIXED,
                issueDate
        );
    }

    // Constructor with explicitly selected day-count convention
    public Bond(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            int paymentsPerYear,
            LocalDate issueDate,
            LocalDate maturityDate,
            DayCountConvention dayCountConvention
    ) {
        this(
                faceValue,
                annualCouponRate,
                paymentsPerYear,
                issueDate,
                maturityDate,
                dayCountConvention,
                issueDate
        );
    }

    // Constructor supporting a configurable valuation date
    public Bond(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            int paymentsPerYear,
            LocalDate issueDate,
            LocalDate maturityDate,
            DayCountConvention dayCountConvention,
            LocalDate valuationDate
    ) {

        if (faceValue == null ||
                faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Face value must be greater than zero"
            );
        }

        if (annualCouponRate == null ||
                annualCouponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Coupon rate cannot be negative or null"
            );
        }

        if (paymentsPerYear != 1 &&
                paymentsPerYear != 2 &&
                paymentsPerYear != 4 &&
                paymentsPerYear != 12) {
            throw new IllegalArgumentException(
                    "Unsupported payment frequency"
            );
        }

        if (issueDate == null || maturityDate == null) {
            throw new IllegalArgumentException(
                    "Issue date and maturity date cannot be null"
            );
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date"
            );
        }

        if (dayCountConvention == null) {
            throw new IllegalArgumentException(
                    "Day-count convention cannot be null"
            );
        }

        if (valuationDate == null) {
            throw new IllegalArgumentException(
                    "Valuation date cannot be null"
            );
        }

        if (valuationDate.isBefore(issueDate) ||
                !valuationDate.isBefore(maturityDate)) {
            throw new IllegalArgumentException(
                    "Valuation date must be on or after issue date "
                            + "and before maturity date"
            );
        }

        this.faceValue = faceValue;
        this.annualCouponRate = annualCouponRate;
        this.paymentsPerYear = paymentsPerYear;
        this.issueDate = issueDate;
        this.maturityDate = maturityDate;
        this.dayCountConvention = dayCountConvention;
        this.valuationDate = valuationDate;
    }

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public BigDecimal getAnnualCouponRate() {
        return annualCouponRate;
    }

    public int getPaymentsPerYear() {
        return paymentsPerYear;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public DayCountConvention getDayCountConvention() {
        return dayCountConvention;
    }

    public LocalDate getValuationDate() {
        return valuationDate;
    }
}
