package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CashFlow {

    private LocalDate paymentDate;
    private BigDecimal couponAmount;
    private BigDecimal principalAmount;

    public CashFlow(
            LocalDate paymentDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount
    ) {
        this.paymentDate = paymentDate;
        this.couponAmount = couponAmount;
        this.principalAmount = principalAmount;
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
        return couponAmount.add(principalAmount);
    }
}