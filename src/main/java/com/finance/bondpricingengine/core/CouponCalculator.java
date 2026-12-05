package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CouponCalculator {

    public BigDecimal calculateCoupon(
            BigDecimal faceValue,
            BigDecimal annualCouponRate,
            BigDecimal yearFraction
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

        if (yearFraction == null ||
                yearFraction.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Year fraction must be greater than zero"
            );
        }

        return faceValue
                .multiply(annualCouponRate)
                .multiply(yearFraction)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
