package com.finance.bondpricingengine.analytics;

import java.util.List;

public class BondAnalyticsResult {

    private final BondSensitivityResult sensitivity;
    private final List<YieldShockResult> yieldShockResults;

    public BondAnalyticsResult(
            BondSensitivityResult sensitivity,
            List<YieldShockResult> yieldShockResults
    ) {
        this.sensitivity = sensitivity;
        this.yieldShockResults = List.copyOf(yieldShockResults);
    }

    public BondSensitivityResult getSensitivity() {
        return sensitivity;
    }

    public List<YieldShockResult> getYieldShockResults() {
        return yieldShockResults;
    }
}
