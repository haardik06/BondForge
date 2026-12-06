package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.finance.bondpricingengine.core.DayCountConvention;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class BondSensitivityRequest {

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

    @NotNull(message = "Valuation date is required")
    private LocalDate valuationDate;

    @NotNull(message = "Annual market yield is required")
    private BigDecimal annualMarketYield;

    @NotNull(message = "Day count convention is required")
    private DayCountConvention dayCountConvention =
            DayCountConvention.ACT_365_FIXED;

    @Min(value = 0, message = "Ex-coupon days cannot be negative")
    private int exCouponDays;

    @NotEmpty(message = "At least one yield shock is required")
    private List<@NotNull Integer> yieldShockBasisPoints;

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

    public LocalDate getValuationDate() {
        return valuationDate;
    }

    public void setValuationDate(LocalDate valuationDate) {
        this.valuationDate = valuationDate;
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

    public int getExCouponDays() {
        return exCouponDays;
    }

    public void setExCouponDays(int exCouponDays) {
        this.exCouponDays = exCouponDays;
    }

    public List<Integer> getYieldShockBasisPoints() {
        return yieldShockBasisPoints;
    }

    public void setYieldShockBasisPoints(
            List<Integer> yieldShockBasisPoints
    ) {
        this.yieldShockBasisPoints = yieldShockBasisPoints;
    }
}
