package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.util.List;

public class BondPricingResponse {

    private BigDecimal calculatedPrice;
    private List<CashFlowDetails> cashFlows;

    public BondPricingResponse(
            BigDecimal calculatedPrice,
            List<CashFlowDetails> cashFlows
    ) {
        this.calculatedPrice = calculatedPrice;
        this.cashFlows = cashFlows;
    }

    public BigDecimal getCalculatedPrice() {
        return calculatedPrice;
    }


    public List<CashFlowDetails> getCashFlows() {
        return cashFlows;
    }
}