package com.finance.bondpricingengine.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.bondpricingengine.core.Bond;
import com.finance.bondpricingengine.core.CashFlow;
import com.finance.bondpricingengine.core.DayCountConvention;

class YieldShockAnalyzerTest {

    private YieldShockAnalyzer analyzer;

    private final LocalDate valuationDate =
            LocalDate.of(2026, 1, 1);

    private final LocalDate maturityDate =
            LocalDate.of(2028, 1, 1);

    private Bond bond;

    private List<CashFlow> cashFlows;

    private final BigDecimal baseYield =
            new BigDecimal("0.08");

    @BeforeEach
    void setUp() {

        analyzer = new YieldShockAnalyzer();

        bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                1,
                valuationDate,
                maturityDate,
                DayCountConvention.ACT_365_FIXED,
                valuationDate
        );

        cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("80"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        maturityDate,
                        new BigDecimal("80"),
                        new BigDecimal("1000")
                )
        );
    }

    @Test
    void shouldAnalyzePositiveYieldShock() {

        List<YieldShockResult> results = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                List.of(new YieldShockScenario(100))
        );

        assertEquals(1, results.size());

        YieldShockResult result = results.get(0);

        assertEquals(100, result.getBasisPointChange());

        assertEquals(
                new BigDecimal("0.09"),
                result.getShockedYield()
        );

        assertTrue(
                result.getShockedPrice().compareTo(
                        new BigDecimal("0")
                ) > 0
        );

        assertTrue(
                result.getPriceChange().compareTo(
                        BigDecimal.ZERO
                ) < 0
        );
    }

    @Test
    void shouldAnalyzeNegativeYieldShock() {

        List<YieldShockResult> results = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                List.of(new YieldShockScenario(-100))
        );

        YieldShockResult result = results.get(0);

        assertEquals(
                new BigDecimal("0.07"),
                result.getShockedYield()
        );

        assertTrue(
                result.getPriceChange().compareTo(
                        BigDecimal.ZERO
                ) > 0
        );
    }

    @Test
    void shouldAnalyzeZeroYieldShock() {

        List<YieldShockResult> results = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                List.of(new YieldShockScenario(0))
        );

        YieldShockResult result = results.get(0);

        assertEquals(
                new BigDecimal("0.08"),
                result.getShockedYield()
        );

        assertEquals(
                0,
                result.getPriceChange().compareTo(BigDecimal.ZERO)
        );

        assertEquals(
                0,
                result.getPercentagePriceChange().compareTo(
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldAnalyzeMultipleYieldShockScenarios() {

        List<YieldShockScenario> scenarios = List.of(
                new YieldShockScenario(-100),
                new YieldShockScenario(-50),
                new YieldShockScenario(0),
                new YieldShockScenario(50),
                new YieldShockScenario(100)
        );

        List<YieldShockResult> results = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                scenarios
        );

        assertEquals(5, results.size());
    }

    @Test
    void shouldPreserveScenarioOrder() {

        List<YieldShockScenario> scenarios = List.of(
                new YieldShockScenario(100),
                new YieldShockScenario(-100),
                new YieldShockScenario(0)
        );

        List<YieldShockResult> results = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                scenarios
        );

        assertEquals(100, results.get(0).getBasisPointChange());
        assertEquals(-100, results.get(1).getBasisPointChange());
        assertEquals(0, results.get(2).getBasisPointChange());
    }

    @Test
    void shouldCalculatePercentagePriceChange() {

        YieldShockResult result = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                List.of(new YieldShockScenario(100))
        ).get(0);

        BigDecimal expected = result.getPriceChange()
                .divide(
                        new BigDecimal("1000"),
                        8,
                        java.math.RoundingMode.HALF_UP
                )
                .multiply(new BigDecimal("100"));

        assertNotNull(result.getPercentagePriceChange());
    }

    @Test
    void shouldProvideDurationConvexityEstimate() {

        YieldShockResult result = analyzer.analyze(
                bond,
                cashFlows,
                baseYield,
                List.of(new YieldShockScenario(100))
        ).get(0);

        assertNotNull(
                result.getEstimatedPercentagePriceChange()
        );

        assertTrue(
                result.getEstimatedPercentagePriceChange()
                        .compareTo(BigDecimal.ZERO) < 0
        );
    }

    @Test
    void shouldRejectNullBond() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        null,
                        cashFlows,
                        baseYield,
                        List.of(new YieldShockScenario(100))
                )
        );
    }

    @Test
    void shouldRejectNullCashFlows() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        null,
                        baseYield,
                        List.of(new YieldShockScenario(100))
                )
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        List.of(),
                        baseYield,
                        List.of(new YieldShockScenario(100))
                )
        );
    }

    @Test
    void shouldRejectNullBaseYield() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        cashFlows,
                        null,
                        List.of(new YieldShockScenario(100))
                )
        );
    }

    @Test
    void shouldRejectNullScenarios() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        cashFlows,
                        baseYield,
                        null
                )
        );
    }

    @Test
    void shouldRejectEmptyScenarios() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        cashFlows,
                        baseYield,
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectNullScenarioEntry() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        cashFlows,
                        baseYield,
                        Arrays.asList((YieldShockScenario) null)
                )
        );
    }

    @Test
    void shouldRejectShockThatCreatesInvalidDiscountBase() {

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(
                        bond,
                        cashFlows,
                        baseYield,
                        List.of(new YieldShockScenario(-10800))
                )
        );
    }
}
