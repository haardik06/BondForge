package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BondDemandElasticityCalculatorTest {

    private final BondDemandElasticityCalculator calculator =
            new BondDemandElasticityCalculator();

    @Test
    void shouldCalculateElasticDemand() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("1000"),
                        new BigDecimal("10000")
                );

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("1100"),
                        new BigDecimal("8000")
                );

        BondDemandElasticityResult result =
                calculator.calculate(first, second);

        assertEquals(
                new BigDecimal("-2.33333333"),
                result.getPriceElasticity()
        );

        assertEquals("ELASTIC", result.getDemandClassification());
    }

    @Test
    void shouldCalculateInelasticDemand() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("100"),
                        new BigDecimal("100")
                );

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("110"),
                        new BigDecimal("95")
                );

        BondDemandElasticityResult result =
                calculator.calculate(first, second);

        assertTrue(
                result.getPriceElasticity().abs()
                        .compareTo(BigDecimal.ONE) < 0
        );

        assertEquals("INELASTIC", result.getDemandClassification());
    }

    @Test
    void shouldCalculateUnitElasticDemand() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("100"),
                        new BigDecimal("12")
                );

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("120"),
                        new BigDecimal("10")
                );

        BondDemandElasticityResult result =
                calculator.calculate(first, second);

        assertEquals(
                new BigDecimal("-1.00000000"),
                result.getPriceElasticity()
        );

        assertEquals("UNIT_ELASTIC", result.getDemandClassification());
    }

    @Test
    void shouldCalculatePercentageChanges() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("1000"),
                        new BigDecimal("10000")
                );

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("1100"),
                        new BigDecimal("8000")
                );

        BondDemandElasticityResult result =
                calculator.calculate(first, second);

        assertEquals(
                new BigDecimal("9.52380952"),
                result.getPricePercentageChange()
        );

        assertEquals(
                new BigDecimal("-22.22222222"),
                result.getQuantityPercentageChange()
        );
    }

    @Test
    void shouldRejectNullFirstObservation() {

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("1100"),
                        new BigDecimal("8000")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(null, second)
        );
    }

    @Test
    void shouldRejectNullSecondObservation() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("1000"),
                        new BigDecimal("10000")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(first, null)
        );
    }

    @Test
    void shouldRejectEqualBondPrices() {

        BondDemandObservation first =
                new BondDemandObservation(
                        new BigDecimal("1000"),
                        new BigDecimal("10000")
                );

        BondDemandObservation second =
                new BondDemandObservation(
                        new BigDecimal("1000"),
                        new BigDecimal("8000")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(first, second)
        );
    }

    @Test
    void shouldRejectNonPositivePriceOrQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new BondDemandObservation(
                        BigDecimal.ZERO,
                        new BigDecimal("100")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new BondDemandObservation(
                        new BigDecimal("100"),
                        BigDecimal.ZERO
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new BondDemandObservation(
                        new BigDecimal("-100"),
                        new BigDecimal("100")
                )
        );
    }
}
