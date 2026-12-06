package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class BondDemandElasticityRequest {

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal initialBondPrice;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal initialQuantityDemanded;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal finalBondPrice;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal finalQuantityDemanded;

    public BigDecimal getInitialBondPrice() {
        return initialBondPrice;
    }

    public void setInitialBondPrice(BigDecimal initialBondPrice) {
        this.initialBondPrice = initialBondPrice;
    }

    public BigDecimal getInitialQuantityDemanded() {
        return initialQuantityDemanded;
    }

    public void setInitialQuantityDemanded(BigDecimal initialQuantityDemanded) {
        this.initialQuantityDemanded = initialQuantityDemanded;
    }

    public BigDecimal getFinalBondPrice() {
        return finalBondPrice;
    }

    public void setFinalBondPrice(BigDecimal finalBondPrice) {
        this.finalBondPrice = finalBondPrice;
    }

    public BigDecimal getFinalQuantityDemanded() {
        return finalQuantityDemanded;
    }

    public void setFinalQuantityDemanded(BigDecimal finalQuantityDemanded) {
        this.finalQuantityDemanded = finalQuantityDemanded;
    }
}
