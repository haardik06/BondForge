
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import ch.obermuhlner.math.big.BigDecimalMath;

public class BondPricer {

    public static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    // Existing flat-yield pricing method.
    public BigDecimal calculatePrice(
            Bond bond,
            List<CashFlow> cashFlows,
            BigDecimal annualMarketYield
    ) {
        if (annualMarketYield == null) {
            throw new IllegalArgumentException(
                    "Market yield cannot be null"
            );
        }

        return calculatePriceInternal(
                bond, cashFlows, annualMarketYield, null
        );
    }

    // New yield-curve pricing method.
    public BigDecimal calculatePriceUsingYieldCurve(
            Bond bond,
            List<CashFlow> cashFlows,
            YieldCurve yieldCurve
    ) {
        if (yieldCurve == null) {
            throw new IllegalArgumentException(
                    "Yield curve cannot be null"
            );
        }

        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        if (!bond.getValuationDate().equals(
                yieldCurve.getValuationDate())) {
            throw new IllegalArgumentException(
                    "Bond and yield curve valuation dates must match"
            );
        }

        return calculatePriceInternal(
                bond, cashFlows, null, yieldCurve
        );
    }

    private BigDecimal calculatePriceInternal(
            Bond bond,
            List<CashFlow> cashFlows,
            BigDecimal flatYield,
            YieldCurve yieldCurve
    ) {

        if (bond == null) {
            throw new IllegalArgumentException(
                    "Bond cannot be null"
            );
        }

        validateInputs(
                cashFlows,
                bond.getPaymentsPerYear()
        );

        LocalDate valuationDate = bond.getValuationDate();
        int paymentsPerYear = bond.getPaymentsPerYear();

        BigDecimal totalPrice = BigDecimal.ZERO;
        LocalDate previousPaymentDate = valuationDate;

        for (CashFlow cashFlow : cashFlows) {

            if (cashFlow == null ||
                    cashFlow.getPaymentDate() == null ||
                    cashFlow.getTotalAmount() == null) {

                throw new IllegalArgumentException(
                        "Invalid cash flow"
                );
            }

            LocalDate paymentDate = cashFlow.getPaymentDate();

            if (!paymentDate.isAfter(previousPaymentDate)) {
                throw new IllegalArgumentException(
                        "Cash flow payment dates must be strictly increasing "
                                + "and after the valuation date"
                );
            }

            // Select the yield for this particular cash flow.
            BigDecimal annualYield = flatYield != null
                    ? flatYield
                    : yieldCurve.getYieldForDate(paymentDate);

            BigDecimal periodicYield = annualYield.divide(
                    BigDecimal.valueOf(paymentsPerYear),
                    MC
            );

            BigDecimal discountBase = BigDecimal.ONE.add(
                    periodicYield,
                    MC
            );

            if (discountBase.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Market yield results in a non-positive discount base"
                );
            }

            BigDecimal yearFraction =
                    dayCountCalculator.calculateYearFraction(
                            valuationDate,
                            paymentDate,
                            bond.getDayCountConvention()
                    );

            BigDecimal exponent = yearFraction.multiply(
                    BigDecimal.valueOf(paymentsPerYear),
                    MC
            );

            BigDecimal discountFactor =
                    calculateFractionalPower(
                            discountBase,
                            exponent
                    );

            BigDecimal presentValue = cashFlow.getTotalAmount()
                    .divide(discountFactor, MC);

            totalPrice = totalPrice.add(
                    presentValue,
                    MC
            );

            previousPaymentDate = paymentDate;
        }

        return totalPrice.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    BigDecimal calculateFractionalPower(
            BigDecimal base,
            BigDecimal exponent
    ) {

        BigDecimal result = BigDecimalMath.pow(
                base,
                exponent,
                MC
        );

        if (result.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ArithmeticException(
                    "Unable to calculate a valid discount factor"
            );
        }

        return result;
    }

    private void validateInputs(
            List<CashFlow> cashFlows,
            int paymentsPerYear
    ) {

        if (cashFlows == null || cashFlows.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cash flows cannot be null or empty"
            );
        }

        if (paymentsPerYear != 1 &&
                paymentsPerYear != 2 &&
                paymentsPerYear != 4 &&
                paymentsPerYear != 12) {

            throw new IllegalArgumentException(
                    "Unsupported payment frequency"
            );
        }
    }
}
