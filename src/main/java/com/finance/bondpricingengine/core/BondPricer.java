package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

public class BondPricer {

    public static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal calculatePrice(
            List<CashFlow> cashFlows,
            BigDecimal annualMarketYield,
            int paymentsPerYear
    ) {
        if(cashFlows == null || cashFlows.isEmpty()) {
            throw new IllegalArgumentException("Cash flows cannot be null or empty");
        }

        if (annualMarketYield == null) {
            throw new IllegalArgumentException("Market yield cannot be null");
        }

        if (paymentsPerYear != 1 &&
                paymentsPerYear != 2 &&
                paymentsPerYear != 4 &&
                paymentsPerYear != 12) {
            throw new IllegalArgumentException("Unsupported payment frequency");
        }

        BigDecimal periodicYield = annualMarketYield.divide(
                BigDecimal.valueOf(paymentsPerYear),
                MC
        );

        BigDecimal discountBase = BigDecimal.ONE.add(periodicYield, MC);

        if (discountBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield results in a non-positive discount base"
            );
        }

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (int i = 0; i < cashFlows.size(); i++){
            CashFlow cashFlow = cashFlows.get(i);

            if (cashFlow == null || cashFlow.getTotalAmount() == null) {
                throw new IllegalArgumentException("Invalid cash flow");
            }

            int period = i + 1;

            BigDecimal discountFactor = discountBase.pow(period, MC);

            BigDecimal presentValue = cashFlow.getTotalAmount().divide(discountFactor, MC);

            totalPrice = totalPrice.add(presentValue, MC);
        }

        return totalPrice.setScale(2, RoundingMode.HALF_UP);
    }
}
