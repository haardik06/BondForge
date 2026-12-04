package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bond {

    private final BigDecimal faceValue;
    private final BigDecimal annualCouponRate;
    private final int paymentsPerYear;
    private final LocalDate issueDate;
    private final LocalDate maturityDate;

    public Bond(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            int paymentsPerYear,
            LocalDate issueDate,
            LocalDate maturityDate
    ) {

        if (faceValue == null || faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Face value must be greater than zero");
        }

        if (annualCouponRate == null ||
                annualCouponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon rate cannot be negative or null");
        }

        if (paymentsPerYear != 1 &&
                paymentsPerYear != 2 &&
                paymentsPerYear != 4 &&
                paymentsPerYear != 12) {
            throw new IllegalArgumentException("Unsupported payment frequency");
        }

        if (issueDate == null || maturityDate == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException("Maturity date must be after issue date");
        }

        this.faceValue = faceValue;
        this.annualCouponRate = annualCouponRate;
        this.paymentsPerYear = paymentsPerYear;
        this.issueDate = issueDate;
        this.maturityDate = maturityDate;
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
}