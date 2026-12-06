package com.finance.bondpricingengine.api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finance.bondpricingengine.analytics.BondDemandElasticityResult;
import com.finance.bondpricingengine.analytics.BondDemandElasticityService;
import com.finance.bondpricingengine.api.dto.BondDemandElasticityRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bonds/analytics")
public class BondDemandElasticityController {

    private final BondDemandElasticityService elasticityService;

    public BondDemandElasticityController(
            BondDemandElasticityService elasticityService
    ) {
        this.elasticityService = elasticityService;
    }

    @PostMapping("/demand-elasticity")
    public BondDemandElasticityResult calculateDemandElasticity(
            @Valid @RequestBody BondDemandElasticityRequest request
    ) {
        return elasticityService.calculate(
                request.getInitialBondPrice(),
                request.getInitialQuantityDemanded(),
                request.getFinalBondPrice(),
                request.getFinalQuantityDemanded()
        );
    }
}
