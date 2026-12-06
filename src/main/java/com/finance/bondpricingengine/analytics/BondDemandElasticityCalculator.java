package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class BondDemandElasticityCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final int SCALE = 8;

    public BondDemandElasticityResult calculate(
            BondDemandObservation first,
            BondDemandObservation second
    ) {
        if (first == null || second == null) {
            throw new IllegalArgumentException(
                    "Both demand observations are required"
            );
        }

        BigDecimal price1 = first.getBondPrice();
        BigDecimal price2 = second.getBondPrice();

        BigDecimal quantity1 = first.getQuantityDemanded();
        BigDecimal quantity2 = second.getQuantityDemanded();

        BigDecimal averagePrice = price1.add(price2, MC)
                .divide(BigDecimal.valueOf(2), MC);

        BigDecimal averageQuantity = quantity1.add(quantity2, MC)
                .divide(BigDecimal.valueOf(2), MC);

        BigDecimal priceChange = price2.subtract(price1, MC)
                .divide(averagePrice, MC);

        if (priceChange.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException(
                    "Bond prices must be different"
            );
        }

        BigDecimal quantityChange = quantity2.subtract(quantity1, MC)
                .divide(averageQuantity, MC);

        BigDecimal elasticity = quantityChange.divide(
                priceChange,
                MC
        );

        BigDecimal absoluteElasticity = elasticity.abs();

        String classification;

        if (absoluteElasticity.compareTo(BigDecimal.ONE) > 0) {
            classification = "ELASTIC";
        } else if (absoluteElasticity.compareTo(BigDecimal.ONE) < 0) {
            classification = "INELASTIC";
        } else {
            classification = "UNIT_ELASTIC";
        }

        return new BondDemandElasticityResult(
                priceChange.multiply(BigDecimal.valueOf(100), MC)
                        .setScale(SCALE, RoundingMode.HALF_UP),
                quantityChange.multiply(BigDecimal.valueOf(100), MC)
                        .setScale(SCALE, RoundingMode.HALF_UP),
                elasticity.setScale(SCALE, RoundingMode.HALF_UP),
                classification
        );
    }
}
