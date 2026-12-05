package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class YieldCurveTest {

    private final LocalDate VALUATION_DATE =
            LocalDate.of(2026, 1, 1);

    private YieldCurve createYieldCurve() {

        return new YieldCurve(
                VALUATION_DATE,
                List.of(
                        new YieldCurvePoint(
                                LocalDate.of(2027, 1, 1),
                                new BigDecimal("0.05")
                        ),
                        new YieldCurvePoint(
                                LocalDate.of(2027, 1, 11),
                                new BigDecimal("0.07")
                        )
                )
        );
    }

   

    @Test
    void shouldReturnExactYieldForExistingMaturityDate() {

        YieldCurve yieldCurve = createYieldCurve();

        BigDecimal result = yieldCurve.getYieldForDate(
                LocalDate.of(2027, 1, 1)
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("0.05"))
        );
    }

    @Test
    void shouldInterpolateYieldBetweenTwoMaturityDates() {

        YieldCurve yieldCurve = createYieldCurve();

        BigDecimal result = yieldCurve.getYieldForDate(
                LocalDate.of(2027, 1, 6)
        );

        assertTrue(
                result.subtract(new BigDecimal("0.06"))
                        .abs()
                        .compareTo(new BigDecimal("0.0000000001")) < 0
        );
    }

    @Test
    void shouldRejectTargetDateBeforeFirstCurvePoint() {

        YieldCurve yieldCurve = createYieldCurve();

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCurve.getYieldForDate(
                        LocalDate.of(2026, 6, 1)
                )
        );
    }

    @Test
    void shouldRejectTargetDateBeyondLastCurvePoint() {

        YieldCurve yieldCurve = createYieldCurve();

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCurve.getYieldForDate(
                        LocalDate.of(2028, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullTargetDate() {

        YieldCurve yieldCurve = createYieldCurve();

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCurve.getYieldForDate(null)
        );
    }

    @Test
    void shouldRejectTargetDateOnOrBeforeValuationDate() {

        YieldCurve yieldCurve = createYieldCurve();

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCurve.getYieldForDate(VALUATION_DATE)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> yieldCurve.getYieldForDate(
                        LocalDate.of(2025, 12, 31)
                )
        );
    }

    

    @Test
    void shouldRejectNullValuationDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(
                        null,
                        List.of(
                                new YieldCurvePoint(
                                        LocalDate.of(2027, 1, 1),
                                        new BigDecimal("0.05")
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectNullPointsList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(VALUATION_DATE, null)
        );
    }

    @Test
    void shouldRejectEmptyPointsList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(VALUATION_DATE, List.of())
        );
    }

    @Test
    void shouldRejectNullPointInsideCurve() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(
                        VALUATION_DATE,
                        Arrays.asList(
                                new YieldCurvePoint(
                                        LocalDate.of(2027, 1, 1),
                                        new BigDecimal("0.05")
                                ),
                                null
                        )
                )
        );
    }

    @Test
    void shouldRejectDuplicateMaturityDates() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(
                        VALUATION_DATE,
                        List.of(
                                new YieldCurvePoint(
                                        LocalDate.of(2027, 1, 1),
                                        new BigDecimal("0.05")
                                ),
                                new YieldCurvePoint(
                                        LocalDate.of(2027, 1, 1),
                                        new BigDecimal("0.06")
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectMaturityOnOrBeforeValuationDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(
                        VALUATION_DATE,
                        List.of(
                                new YieldCurvePoint(
                                        VALUATION_DATE,
                                        new BigDecimal("0.05")
                                )
                        )
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new YieldCurve(
                        VALUATION_DATE,
                        List.of(
                                new YieldCurvePoint(
                                        LocalDate.of(2025, 12, 31),
                                        new BigDecimal("0.05")
                                )
                        )
                )
        );
    }

    

    @Test
    void shouldRetrieveTreasuryYieldCurve() {

        TreasuryMarketDataProvider provider =
                new TreasuryMarketDataProvider();

        YieldCurve curve = provider.getYieldCurve(
                LocalDate.now()
        );

        assertNotNull(curve);
        assertTrue(curve.getPoints().size() > 0);
    }
}
