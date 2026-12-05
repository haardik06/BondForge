package com.finance.bondpricingengine.api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BatchBondPricingRequest {

    @NotEmpty(message = "At least one bond is required")
    @Size(max = 100, message = "Maximum 100 bonds allowed per batch")
    private List<@NotNull @Valid BondPricingRequest> bonds;

    public List<BondPricingRequest> getBonds() {
        return bonds;
    }

    public void setBonds(List<BondPricingRequest> bonds) {
        this.bonds = bonds;
    }
}
