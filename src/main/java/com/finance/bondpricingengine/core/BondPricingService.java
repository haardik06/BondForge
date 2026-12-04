
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.util.List;

public class BondPricingService {

    private final CashFlowGenerator cashFlowGenerator;
    private final BondPricer bondPricer;

    public BondPricingService() {
        this.cashFlowGenerator = new CashFlowGenerator();
        this.bondPricer = new BondPricer();
    }

    public BondPricingResult priceBond(
            Bond bond,
            BigDecimal annualMarketYield
    ) {

        if (bond == null) {
            throw new IllegalArgumentException("Bond cannot be null");
        }


        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(bond);


        BigDecimal calculatedPrice = bondPricer.calculatePrice(
                cashFlows,
                annualMarketYield,
                bond.getPaymentsPerYear()
        );

        return new BondPricingResult(calculatedPrice, cashFlows);
    }

    public BigDecimal calculateBondPrice(
            Bond bond,
            BigDecimal annualMarketYield
    ) {

        return priceBond(bond, annualMarketYield).getCalculatedPrice();
    }
}
