package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

public class BondDemandObservation {

    private final BigDecimal bondPrice;
    private final BigDecimal quantityDemanded;

    public BondDemandObservation(
            BigDecimal bondPrice,
            BigDecimal quantityDemanded
    ) {
        if (bondPrice == null ||
                bondPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Bond price must be greater than zero"
            );
        }

        if (quantityDemanded == null ||
                quantityDemanded.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Quantity demanded must be greater than zero"
            );
        }

        this.bondPrice = bondPrice;
        this.quantityDemanded = quantityDemanded;
    }

    public BigDecimal getBondPrice() {
        return bondPrice;
    }

    public BigDecimal getQuantityDemanded() {
        return quantityDemanded;
    }
}
