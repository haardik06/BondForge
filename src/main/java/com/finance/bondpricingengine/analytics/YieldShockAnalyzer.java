
package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricer;
import com.finance.bondpricingengine.core.CashFlow;

public class YieldShockAnalyzer {

    private static final int RESULT_SCALE = 8;

    private final BondPricer bondPricer =
            new BondPricer();

    private final BondSensitivityCalculator sensitivityCalculator =
            new BondSensitivityCalculator();

    public List<YieldShockResult> analyze(
            Bond bond,
            List<CashFlow> cashFlows,
            BigDecimal baseYield,
            List<YieldShockScenario> scenarios
    ) {

        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        if (cashFlows == null || cashFlows.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cash flows cannot be null or empty"
            );
        }

        if (baseYield == null) {
            throw new IllegalArgumentException(
                    "Base yield cannot be null"
            );
        }

        if (scenarios == null || scenarios.isEmpty()) {
            throw new IllegalArgumentException(
                    "Scenarios cannot be null or empty"
            );
        }

        BigDecimal basePrice = bondPricer.calculatePrice(
                bond,
                cashFlows,
                baseYield
        );

        if (basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Base bond price must be greater than zero"
            );
        }

        BondSensitivityResult sensitivity =
                sensitivityCalculator.calculate(
                        bond,
                        cashFlows,
                        baseYield
                );

        BigDecimal modifiedDuration =
                sensitivity.getModifiedDuration();

        BigDecimal convexity =
                sensitivity.getConvexity();

        List<YieldShockResult> results = new ArrayList<>();

        for (YieldShockScenario scenario : scenarios) {

            if (scenario == null) {
                throw new IllegalArgumentException(
                        "Scenario cannot be null"
                );
            }

            BigDecimal yieldChange =
                    BigDecimal.valueOf(
                            scenario.getBasisPointChange()
                    ).divide(
                            BigDecimal.valueOf(10000),
                            BondPricer.MC
                    );

            BigDecimal shockedYield = baseYield.add(
                    yieldChange,
                    BondPricer.MC
            );

            BigDecimal shockedPrice =
                    bondPricer.calculatePrice(
                            bond,
                            cashFlows,
                            shockedYield
                    );

            BigDecimal priceChange = shockedPrice.subtract(
                    basePrice,
                    BondPricer.MC
            );

            BigDecimal percentagePriceChange =
                    priceChange.divide(
                            basePrice,
                            BondPricer.MC
                    ).multiply(
                            BigDecimal.valueOf(100),
                            BondPricer.MC
                    );

            BigDecimal durationEffect =
                    modifiedDuration.multiply(
                            yieldChange,
                            BondPricer.MC
                    ).negate();

            BigDecimal convexityEffect =
                    convexity.multiply(
                            yieldChange.multiply(
                                    yieldChange,
                                    BondPricer.MC
                            ),
                            BondPricer.MC
                    ).multiply(
                            new BigDecimal("0.5"),
                            BondPricer.MC
                    );

            BigDecimal estimatedPercentagePriceChange =
                    durationEffect.add(
                            convexityEffect,
                            BondPricer.MC
                    ).multiply(
                            BigDecimal.valueOf(100),
                            BondPricer.MC
                    );

            results.add(
                    new YieldShockResult(
                            scenario.getBasisPointChange(),
                            shockedYield,
                            shockedPrice,
                            priceChange.setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            ),
                            percentagePriceChange.setScale(
                                    RESULT_SCALE,
                                    RoundingMode.HALF_UP
                            ),
                            estimatedPercentagePriceChange.setScale(
                                    RESULT_SCALE,
                                    RoundingMode.HALF_UP
                            )
                    )
            );
        }

        return results;
    }
}
