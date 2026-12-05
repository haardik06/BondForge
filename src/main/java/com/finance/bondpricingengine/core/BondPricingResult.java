
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class BondPricingResult {

    private final BigDecimal dirtyPrice;
    private final BigDecimal accruedInterest;
    private final BigDecimal cleanPrice;
    private final List<CashFlow> cashFlows;

    public BondPricingResult(
            BigDecimal dirtyPrice,
            BigDecimal accruedInterest,
            List<CashFlow> cashFlows
    ) {

        if (dirtyPrice == null || accruedInterest == null) {
            throw new IllegalArgumentException(
                    "Dirty price and accrued interest cannot be null"
            );
        }

        if (cashFlows == null) {
            throw new IllegalArgumentException(
                    "Cash flows cannot be null"
            );
        }

        this.dirtyPrice = dirtyPrice.setScale(
                2, RoundingMode.HALF_UP
        );

        this.accruedInterest = accruedInterest.setScale(
                2, RoundingMode.HALF_UP
        );

        this.cleanPrice = this.dirtyPrice
                .subtract(this.accruedInterest)
                .setScale(2, RoundingMode.HALF_UP);

        this.cashFlows = List.copyOf(cashFlows);
    }

    public BondPricingResult(
            BigDecimal calculatedPrice,
            List<CashFlow> cashFlows
    ) {
        this(
                calculatedPrice,
                BigDecimal.ZERO,
                cashFlows
        );
    }

    public BigDecimal getDirtyPrice() {
        return dirtyPrice;
    }

    public BigDecimal getAccruedInterest() {
        return accruedInterest;
    }

    public BigDecimal getCleanPrice() {
        return cleanPrice;
    }

    public BigDecimal getCalculatedPrice() {
        return dirtyPrice;
    }

    public List<CashFlow> getCashFlows() {
        return cashFlows;
    }
}
