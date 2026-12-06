package com.finance.bondpricingengine.api.dto;

import java.math.BigDecimal;
import java.util.List;

import com.finance.bondpricingengine.analytics.BondAnalyticsResult;

public class BondSensitivityResponse {

    private final BigDecimal macaulayDuration;
    private final BigDecimal modifiedDuration;
    private final BigDecimal convexity;
    private final List<YieldShockDetails> yieldShockResults;

    public BondSensitivityResponse(BondAnalyticsResult result) {

        this.macaulayDuration =
                result.getSensitivity().getMacaulayDuration();

        this.modifiedDuration =
                result.getSensitivity().getModifiedDuration();

        this.convexity =
                result.getSensitivity().getConvexity();

        this.yieldShockResults =
                result.getYieldShockResults()
                        .stream()
                        .map(YieldShockDetails::new)
                        .toList();
    }

    public BigDecimal getMacaulayDuration() {
        return macaulayDuration;
    }

    public BigDecimal getModifiedDuration() {
        return modifiedDuration;
    }

    public BigDecimal getConvexity() {
        return convexity;
    }

    public List<YieldShockDetails> getYieldShockResults() {
        return yieldShockResults;
    }

    public static class YieldShockDetails {

        private final int basisPointChange;
        private final BigDecimal shockedYield;
        private final BigDecimal shockedPrice;
        private final BigDecimal priceChange;
        private final BigDecimal percentagePriceChange;
        private final BigDecimal estimatedPercentagePriceChange;

        public YieldShockDetails(
                com.finance.bondpricingengine.analytics.YieldShockResult result
        ) {
            this.basisPointChange = result.getBasisPointChange();
            this.shockedYield = result.getShockedYield();
            this.shockedPrice = result.getShockedPrice();
            this.priceChange = result.getPriceChange();
            this.percentagePriceChange =
                    result.getPercentagePriceChange();
            this.estimatedPercentagePriceChange =
                    result.getEstimatedPercentagePriceChange();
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
}
