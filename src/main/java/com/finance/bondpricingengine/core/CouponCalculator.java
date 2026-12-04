package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CouponCalculator {

    public BigDecimal calculateCoupon(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            int paymentsPerYear
    ) {

        if (faceValue == null || faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Face value must be greater than zero");
        }

        if (annualCouponRate == null || annualCouponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon rate cannot be negative or null");
        }

        if (paymentsPerYear <= 0) {
            throw new IllegalArgumentException("Payments per year must be greater than zero");
        }

        BigDecimal annualCoupon = faceValue.multiply(annualCouponRate);

        BigDecimal couponPerPayment = annualCoupon.divide(
                BigDecimal.valueOf(paymentsPerYear),
                2,
                RoundingMode.HALF_UP
        );
        return couponPerPayment;
    }
}
