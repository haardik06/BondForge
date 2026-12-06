package com.finance.bondpricingengine.analytics;

public class YieldShockScenario {

    private final int basisPointChange;

    public YieldShockScenario(int basisPointChange) {
        this.basisPointChange = basisPointChange;
    }

    public int getBasisPointChange() {
        return basisPointChange;
    }
}
