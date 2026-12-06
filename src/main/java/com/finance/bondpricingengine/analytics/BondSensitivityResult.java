
package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

public class BondSensitivityResult {

    private final BigDecimal macaulayDuration;
    private final BigDecimal modifiedDuration;
    private final BigDecimal convexity;

    public BondSensitivityResult(
            BigDecimal macaulayDuration,
            BigDecimal modifiedDuration,
            BigDecimal convexity
    ) {
        this.macaulayDuration = macaulayDuration;
        this.modifiedDuration = modifiedDuration;
        this.convexity = convexity;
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
}
