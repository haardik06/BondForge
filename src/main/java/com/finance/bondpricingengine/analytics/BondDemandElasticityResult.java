package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

public class BondDemandElasticityResult {

    private final BigDecimal pricePercentageChange;
    private final BigDecimal quantityPercentageChange;
    private final BigDecimal priceElasticity;
    private final String demandClassification;

    public BondDemandElasticityResult(
            BigDecimal pricePercentageChange,
            BigDecimal quantityPercentageChange,
            BigDecimal priceElasticity,
            String demandClassification
    ) {
        this.pricePercentageChange = pricePercentageChange;
        this.quantityPercentageChange = quantityPercentageChange;
        this.priceElasticity = priceElasticity;
        this.demandClassification = demandClassification;
    }

    public BigDecimal getPricePercentageChange() {
        return pricePercentageChange;
    }

    public BigDecimal getQuantityPercentageChange() {
        return quantityPercentageChange;
    }

    public BigDecimal getPriceElasticity() {
        return priceElasticity;
    }

    public String getDemandClassification() {
        return demandClassification;
    }
}
