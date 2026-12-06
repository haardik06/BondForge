
package com.finance.bondpricingengine.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finance.bondpricingengine.analytics.BondAnalyticsResult;
import com.finance.bondpricingengine.analytics.BondAnalyticsService;
import com.finance.bondpricingengine.api.dto.BondPricingRequest;
import com.finance.bondpricingengine.api.dto.BondPricingResponse;
import com.finance.bondpricingengine.api.dto.BondSensitivityRequest;
import com.finance.bondpricingengine.api.dto.BondSensitivityResponse;
import com.finance.bondpricingengine.api.dto.CashFlowDetails;
import com.finance.bondpricingengine.api.dto.MarketDataBondPricingRequest;
import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricingResult;
import com.finance.bondpricingengine.core.BondPricingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bonds")
public class BondPricingController {

    private final BondPricingService bondPricingService;
    private final BondAnalyticsService bondAnalyticsService;

    public BondPricingController(
            BondPricingService bondPricingService,
            BondAnalyticsService bondAnalyticsService
    ) {
        this.bondPricingService = bondPricingService;
        this.bondAnalyticsService = bondAnalyticsService;
    }

    @PostMapping("/price")
    public BondPricingResponse calculateBondPrice(
            @Valid @RequestBody BondPricingRequest request
    ) {
        Bond bond = new Bond(
                request.getFaceValue(),
                request.getAnnualCouponRate(),
                request.getPaymentsPerYear(),
                request.getIssueDate(),
                request.getMaturityDate(),
                request.getDayCountConvention()
        );

        BondPricingResult result = bondPricingService.priceBond(
                bond,
                request.getAnnualMarketYield()
        );

        return createResponse(result);
    }

    @PostMapping("/price/market-data")
    public BondPricingResponse calculateBondPriceUsingMarketData(
            @Valid @RequestBody MarketDataBondPricingRequest request
    ) {
        Bond bond = new Bond(
                request.getFaceValue(),
                request.getAnnualCouponRate(),
                request.getPaymentsPerYear(),
                request.getIssueDate(),
                request.getMaturityDate(),
                request.getDayCountConvention(),
                request.getValuationDate()
        );

        BondPricingResult result =
                bondPricingService.priceBondUsingMarketData(
                        bond,
                        request.getExCouponDays()
                );

        return createResponse(result);
    }

    @PostMapping("/analytics/yield-shock")
    public BondSensitivityResponse analyzeBondSensitivity(
            @Valid @RequestBody BondSensitivityRequest request
    ) {
        Bond bond = new Bond(
                request.getFaceValue(),
                request.getAnnualCouponRate(),
                request.getPaymentsPerYear(),
                request.getIssueDate(),
                request.getMaturityDate(),
                request.getDayCountConvention(),
                request.getValuationDate()
        );

        BondAnalyticsResult result =
                bondAnalyticsService.analyze(
                        bond,
                        request.getAnnualMarketYield(),
                        request.getExCouponDays(),
                        request.getYieldShockBasisPoints()
                );

        return new BondSensitivityResponse(result);
    }

    private BondPricingResponse createResponse(
            BondPricingResult result
    ) {
        List<CashFlowDetails> cashFlowDetails =
                result.getCashFlows().stream()
                        .map(cashFlow -> new CashFlowDetails(
                                cashFlow.getPaymentDate(),
                                cashFlow.getCouponAmount(),
                                cashFlow.getPrincipalAmount(),
                                cashFlow.getTotalAmount()
                        ))
                        .toList();

        return new BondPricingResponse(
                result.getCalculatedPrice(),
                cashFlowDetails
        );
    }
}
