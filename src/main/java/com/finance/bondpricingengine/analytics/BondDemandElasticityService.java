package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class BondDemandElasticityService {

    private final BondDemandElasticityCalculator calculator =
            new BondDemandElasticityCalculator();

    public BondDemandElasticityResult calculate(
            BigDecimal initialBondPrice,
            BigDecimal initialQuantityDemanded,
            BigDecimal finalBondPrice,
            BigDecimal finalQuantityDemanded
    ) {

        BondDemandObservation initialObservation =
                new BondDemandObservation(
                        initialBondPrice,
                        initialQuantityDemanded
                );

        BondDemandObservation finalObservation =
                new BondDemandObservation(
                        finalBondPrice,
                        finalQuantityDemanded
                );

        return calculator.calculate(
                initialObservation,
                finalObservation
        );
    }
}
