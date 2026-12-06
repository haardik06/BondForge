
package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.CashFlow;
import com.finance.bondpricingengine.core.CashFlowGenerator;

@Service 
public class BondAnalyticsService {

    private final CashFlowGenerator cashFlowGenerator =
            new CashFlowGenerator();

    private final BondSensitivityCalculator sensitivityCalculator =
            new BondSensitivityCalculator();

    private final YieldShockAnalyzer yieldShockAnalyzer =
            new YieldShockAnalyzer();

    public BondAnalyticsResult analyze(
            Bond bond,
            BigDecimal annualMarketYield,
            int exCouponDays,
            List<Integer> yieldShockBasisPoints
    ) {

        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        if (annualMarketYield == null) {
            throw new IllegalArgumentException(
                    "Annual market yield cannot be null"
            );
        }

        if (exCouponDays < 0) {
            throw new IllegalArgumentException(
                    "Ex-coupon days cannot be negative"
            );
        }

        if (yieldShockBasisPoints == null ||
                yieldShockBasisPoints.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one yield shock is required"
            );
        }

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(
                        bond,
                        exCouponDays
                );

        BondSensitivityResult sensitivity =
                sensitivityCalculator.calculate(
                        bond,
                        cashFlows,
                        annualMarketYield
                );

        List<YieldShockScenario> scenarios =
                yieldShockBasisPoints.stream()
                        .map(YieldShockScenario::new)
                        .toList();

        List<YieldShockResult> shockResults =
                yieldShockAnalyzer.analyze(
                        bond,
                        cashFlows,
                        annualMarketYield,
                        scenarios
                );

        return new BondAnalyticsResult(
                sensitivity,
                shockResults
        );
    }
}
