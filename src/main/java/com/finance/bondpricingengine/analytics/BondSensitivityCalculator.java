package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.BondPricer;
import com.finance.bondpricingengine.core.CashFlow;
import com.finance.bondpricingengine.core.DayCountCalculator;

import ch.obermuhlner.math.big.BigDecimalMath;

public class BondSensitivityCalculator {

    private static final int RESULT_SCALE = 8;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public BondSensitivityResult calculate(
            Bond bond,
            List<CashFlow> cashFlows,
            BigDecimal annualMarketYield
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

        if (annualMarketYield == null) {
            throw new IllegalArgumentException(
                    "Market yield cannot be null"
            );
        }

        int frequency = bond.getPaymentsPerYear();

        BigDecimal periodicYield = annualMarketYield.divide(
                BigDecimal.valueOf(frequency),
                BondPricer.MC
        );

        BigDecimal discountBase = BigDecimal.ONE.add(
                periodicYield,
                BondPricer.MC
        );

        if (discountBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield results in a non-positive discount base"
            );
        }

        BigDecimal totalPresentValue = BigDecimal.ZERO;
        BigDecimal weightedTime = BigDecimal.ZERO;
        BigDecimal weightedConvexity = BigDecimal.ZERO;

        LocalDate valuationDate = bond.getValuationDate();
        LocalDate previousPaymentDate = valuationDate;

        for (CashFlow cashFlow : cashFlows) {

            if (cashFlow == null ||
                    cashFlow.getPaymentDate() == null ||
                    cashFlow.getCouponAmount() == null ||
                    cashFlow.getPrincipalAmount() == null) {

                throw new IllegalArgumentException(
                        "Invalid cash flow"
                );
            }

            LocalDate paymentDate = cashFlow.getPaymentDate();

            if (!paymentDate.isAfter(previousPaymentDate)) {
                throw new IllegalArgumentException(
                        "Cash flow dates must be strictly increasing "
                                + "and after valuation date"
                );
            }

            BigDecimal cashFlowAmount = cashFlow.getTotalAmount();

            BigDecimal yearFraction =
                    dayCountCalculator.calculateYearFraction(
                            valuationDate,
                            paymentDate,
                            bond.getDayCountConvention()
                    );

            BigDecimal exponent = yearFraction.multiply(
                    BigDecimal.valueOf(frequency),
                    BondPricer.MC
            );

            BigDecimal discountFactor = BigDecimalMath.pow(
                    discountBase,
                    exponent,
                    BondPricer.MC
            );

            BigDecimal presentValue = cashFlowAmount.divide(
                    discountFactor,
                    BondPricer.MC
            );

            totalPresentValue = totalPresentValue.add(
                    presentValue,
                    BondPricer.MC
            );

            weightedTime = weightedTime.add(
                    presentValue.multiply(
                            yearFraction,
                            BondPricer.MC
                    ),
                    BondPricer.MC
            );

            BigDecimal convexityTerm = yearFraction.multiply(
                    yearFraction.add(
                            BigDecimal.ONE.divide(
                                    BigDecimal.valueOf(frequency),
                                    BondPricer.MC
                            ),
                            BondPricer.MC
                    ),
                    BondPricer.MC
            );

            BigDecimal convexityContribution = presentValue
                    .multiply(convexityTerm, BondPricer.MC);

            weightedConvexity = weightedConvexity.add(
                    convexityContribution,
                    BondPricer.MC
            );

            previousPaymentDate = paymentDate;
        }

        if (totalPresentValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total present value must be greater than zero"
            );
        }

        BigDecimal macaulayDuration = weightedTime.divide(
                totalPresentValue,
                BondPricer.MC
        );

        BigDecimal modifiedDuration = macaulayDuration.divide(
                discountBase,
                BondPricer.MC
        );

        BigDecimal convexity = weightedConvexity.divide(
                totalPresentValue,
                BondPricer.MC
        ).divide(
                discountBase.multiply(
                        discountBase,
                        BondPricer.MC
                ),
                BondPricer.MC
        );

        return new BondSensitivityResult(
                macaulayDuration.setScale(
                        RESULT_SCALE,
                        RoundingMode.HALF_UP
                ),
                modifiedDuration.setScale(
                        RESULT_SCALE,
                        RoundingMode.HALF_UP
                ),
                convexity.setScale(
                        RESULT_SCALE,
                        RoundingMode.HALF_UP
                )
        );
    }
}
