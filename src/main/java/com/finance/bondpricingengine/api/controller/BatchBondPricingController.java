
package com.finance.bondpricingengine.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finance.bondpricingengine.api.dto.BatchBondPricingRequest;
import com.finance.bondpricingengine.api.dto.BondPricingRequest;
import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricingResult;
import com.finance.bondpricingengine.core.BondPricingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bonds")
public class BatchBondPricingController {

    private static final int PARALLEL_THRESHOLD = 10;

    private final BondPricingService bondPricingService;

    public BatchBondPricingController(
            BondPricingService bondPricingService
    ) {
        this.bondPricingService = bondPricingService;
    }

    @PostMapping("/price/batch")
    public ResponseEntity<List<BondPricingResult>> priceBatch(
            @Valid @RequestBody BatchBondPricingRequest request
    ) {

        List<BondPricingRequest> bonds = request.getBonds();

        List<BondPricingResult> results;

        if (bonds.size() >= PARALLEL_THRESHOLD) {

            // Parallel processing for larger batches.
            results = bonds.parallelStream()
                    .map(this::priceSingleBond)
                    .toList();

        } else {

            // Sequential processing for smaller batches.
            results = bonds.stream()
                    .map(this::priceSingleBond)
                    .toList();
        }

        return ResponseEntity.ok(results);
    }

    private BondPricingResult priceSingleBond(
            BondPricingRequest bondRequest
    ) {

        Bond bond = new Bond(
                bondRequest.getFaceValue(),
                bondRequest.getAnnualCouponRate(),
                bondRequest.getPaymentsPerYear(),
                bondRequest.getIssueDate(),
                bondRequest.getMaturityDate(),
                bondRequest.getDayCountConvention()
        );

        return bondPricingService.priceBond(
                bond,
                bondRequest.getAnnualMarketYield()
        );
    }
}

