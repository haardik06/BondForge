package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.util.List;

public class BondPricingResult {

    private final BigDecimal calculatedPrice;
    private final List<CashFlow> cashFlows;

    public BondPricingResult(
            BigDecimal calculatedPrice,
            List<CashFlow> cashFlows
    ) {
        this.calculatedPrice = calculatedPrice;
        this.cashFlows = List.copyOf(cashFlows);
    }

    public BigDecimal getCalculatedPrice() {
        return calculatedPrice;
    }

    public List<CashFlow> getCashFlows() {
        return cashFlows;
    }
}