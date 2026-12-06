package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

public class YieldShockResult {

    private final int basisPointChange;
    private final BigDecimal shockedYield;
    private final BigDecimal shockedPrice;
    private final BigDecimal priceChange;
    private final BigDecimal percentagePriceChange;
    private final BigDecimal estimatedPercentagePriceChange;

    public YieldShockResult(
            int basisPointChange,
            BigDecimal shockedYield,
            BigDecimal shockedPrice,
            BigDecimal priceChange,
            BigDecimal percentagePriceChange,
            BigDecimal estimatedPercentagePriceChange
    ) {
        this.basisPointChange = basisPointChange;
        this.shockedYield = shockedYield;
        this.shockedPrice = shockedPrice;
        this.priceChange = priceChange;
        this.percentagePriceChange = percentagePriceChange;
        this.estimatedPercentagePriceChange =
                estimatedPercentagePriceChange;
    }

    public int getBasisPointChange() {
        return basisPointChange;
    }

    public BigDecimal getShockedYield() {
        return shockedYield;
    }

    public BigDecimal getShockedPrice() {
        return shockedPrice;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public BigDecimal getPercentagePriceChange() {
        return percentagePriceChange;
    }

    public BigDecimal getEstimatedPercentagePriceChange() {
        return estimatedPercentagePriceChange;
    }
}
