package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;

public class YieldCurvePoint {

    private final LocalDate maturityDate;
    private final BigDecimal annualYield;

    public YieldCurvePoint(
            LocalDate maturityDate,
            BigDecimal annualYield
    ) {

        if (maturityDate == null) {
            throw new IllegalArgumentException(
                    "Maturity date cannot be null"
            );
        }

        if (annualYield == null) {
            throw new IllegalArgumentException(
                    "Annual yield cannot be null"
            );
        }

        this.maturityDate = maturityDate;
        this.annualYield = annualYield;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public BigDecimal getAnnualYield() {
        return annualYield;
    }
}
