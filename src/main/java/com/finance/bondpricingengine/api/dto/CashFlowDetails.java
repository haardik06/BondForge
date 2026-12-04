package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CashFlowDetails {

    private LocalDate paymentDate;
    private BigDecimal couponAmount;
    private BigDecimal principalAmount;
    private BigDecimal totalAmount;

    public CashFlowDetails(
            LocalDate paymentDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount,
            BigDecimal totalAmount
    ) {
        this.paymentDate = paymentDate;
        this.couponAmount = couponAmount;
        this.principalAmount = principalAmount;
        this.totalAmount = totalAmount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getCouponAmount() {
        return couponAmount;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}