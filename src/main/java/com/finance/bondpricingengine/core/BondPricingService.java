
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;


@Service 
public class BondPricingService {

    private final CashFlowGenerator cashFlowGenerator;
    private final BondPricer bondPricer;
    private final AccruedInterestCalculator accruedInterestCalculator;
    private final MarketDataProvider marketDataProvider;

    public BondPricingService() {
        this(new TreasuryMarketDataProvider());
    }

    public BondPricingService(MarketDataProvider marketDataProvider) {

        if (marketDataProvider == null) {
            throw new IllegalArgumentException(
                    "Market data provider cannot be null"
            );
        }

        this.marketDataProvider = marketDataProvider;
        this.cashFlowGenerator = new CashFlowGenerator();
        this.bondPricer = new BondPricer();
        this.accruedInterestCalculator =
                new AccruedInterestCalculator();
    }

    public BondPricingResult priceBond(
            Bond bond,
            BigDecimal annualMarketYield
    ) {
        return priceBond(bond, annualMarketYield, 0);
    }

    public BondPricingResult priceBond(
            Bond bond,
            BigDecimal annualMarketYield,
            int exCouponDays
    ) {
        validateBondAndExCouponDays(bond, exCouponDays);

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(
                        bond, exCouponDays
                );

        BigDecimal dirtyPrice = bondPricer.calculatePrice(
                bond, cashFlows, annualMarketYield
        );

        BigDecimal accruedInterest =
                accruedInterestCalculator.calculateAccruedInterest(
                        bond, exCouponDays
                );

        return new BondPricingResult(
                dirtyPrice, accruedInterest, cashFlows
        );
    }

    // New Treasury yield-curve pricing.
    public BondPricingResult priceBondUsingMarketData(
            Bond bond
    ) {
        return priceBondUsingMarketData(bond, 0);
    }

    public BondPricingResult priceBondUsingMarketData(
            Bond bond,
            int exCouponDays
    ) {
        validateBondAndExCouponDays(bond, exCouponDays);

        // Fetch the curve for the bond's valuation date.
        YieldCurve yieldCurve =
                marketDataProvider.getYieldCurve(
                        bond.getValuationDate()
                );

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(
                        bond, exCouponDays
                );

        BigDecimal dirtyPrice =
                bondPricer.calculatePriceUsingYieldCurve(
                        bond, cashFlows, yieldCurve
                );

        BigDecimal accruedInterest =
                accruedInterestCalculator.calculateAccruedInterest(
                        bond, exCouponDays
                );

        return new BondPricingResult(
                dirtyPrice, accruedInterest, cashFlows
        );
    }

    public BigDecimal calculateBondPrice(
            Bond bond,
            BigDecimal annualMarketYield
    ) {
        return priceBond(bond, annualMarketYield).getDirtyPrice();
    }

    public BigDecimal calculateCleanBondPrice(
            Bond bond,
            BigDecimal annualMarketYield
    ) {
        return priceBond(bond, annualMarketYield).getCleanPrice();
    }

    private void validateBondAndExCouponDays(
            Bond bond,
            int exCouponDays
    ) {
        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        if (exCouponDays < 0) {
            throw new IllegalArgumentException(
                    "Ex-coupon days cannot be negative"
            );
        }
    }
}
