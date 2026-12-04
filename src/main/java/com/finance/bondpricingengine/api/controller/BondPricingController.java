package com.finance.bondpricingengine.api.controller;

import com.finance.bondpricingengine.api.dto.BondPricingRequest;
import com.finance.bondpricingengine.api.dto.BondPricingResponse;
import com.finance.bondpricingengine.api.dto.CashFlowDetails;
import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricingResult;
import com.finance.bondpricingengine.core.BondPricingService;
import com.finance.bondpricingengine.core.CashFlow;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bonds")
public class BondPricingController {

    private final BondPricingService bondPricingService;

    public BondPricingController(BondPricingService bondPricingService) {
        this.bondPricingService = bondPricingService;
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
                request.getMaturityDate()
        );

        BondPricingResult result = bondPricingService.priceBond(
                bond,
                request.getAnnualMarketYield()
        );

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