
package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.finance.bondpricingengine.core.DayCountConvention;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class MarketDataBondPricingRequest {

    @NotNull(message = "Face value is required")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal faceValue;

    @NotNull(message = "Annual coupon rate is required")
    @DecimalMin(value = "0.0")
    private BigDecimal annualCouponRate;

    @NotNull(message = "Payments per year is required")
    @Min(1)
    private Integer paymentsPerYear;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "Maturity date is required")
    private LocalDate maturityDate;

    @NotNull(message = "Valuation date is required")
    private LocalDate valuationDate;

    private DayCountConvention dayCountConvention =
            DayCountConvention.ACT_365_FIXED;

    @Min(value = 0, message = "Ex-coupon days cannot be negative")
    private Integer exCouponDays = 0;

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

    public DayCountConvention getDayCountConvention() {
        return dayCountConvention;
    }

    public void setDayCountConvention(
            DayCountConvention dayCountConvention
    ) {
        this.dayCountConvention = dayCountConvention;
    }

    public Integer getExCouponDays() {
        return exCouponDays;
    }

    public void setExCouponDays(Integer exCouponDays) {
        this.exCouponDays = exCouponDays;
    }
}
