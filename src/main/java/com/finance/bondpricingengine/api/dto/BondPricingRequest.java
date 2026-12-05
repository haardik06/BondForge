package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.finance.bondpricingengine.core.DayCountConvention;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BondPricingRequest {

    @NotNull(message = "Face value is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Face value must be greater than zero")
    private BigDecimal faceValue;

    @NotNull(message = "Annual coupon rate is required")
    @DecimalMin(value = "0.0",
            message = "Coupon rate cannot be negative")
    private BigDecimal annualCouponRate;

    @NotNull(message = "Payments per year is required")
    @Min(value = 1, message = "Payments per year must be positive")
    private Integer paymentsPerYear;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "Maturity date is required")
    private LocalDate maturityDate;

    @NotNull(message = "Annual market yield is required")
    private BigDecimal annualMarketYield;

    private DayCountConvention dayCountConvention =
            DayCountConvention.ACT_365_FIXED;

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public void setFaceValue(BigDecimal faceValue) {
        this.faceValue = faceValue;
    }

    public BigDecimal getAnnualCouponRate() {
        return annualCouponRate;
    }

    public void setAnnualCouponRate(BigDecimal annualCouponRate) {
        this.annualCouponRate = annualCouponRate;
    }

    public Integer getPaymentsPerYear() {
        return paymentsPerYear;
    }

    public void setPaymentsPerYear(Integer paymentsPerYear) {
        this.paymentsPerYear = paymentsPerYear;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }

    public BigDecimal getAnnualMarketYield() {
        return annualMarketYield;
    }

    public void setAnnualMarketYield(BigDecimal annualMarketYield) {
        this.annualMarketYield = annualMarketYield;
    }

    public DayCountConvention getDayCountConvention() {
        return dayCountConvention;
    }

    public void setDayCountConvention(
            DayCountConvention dayCountConvention
    ) {
        this.dayCountConvention = dayCountConvention;
    }
}
