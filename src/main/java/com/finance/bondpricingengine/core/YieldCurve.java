
package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class YieldCurve {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final LocalDate valuationDate;
    private final List<YieldCurvePoint> points;

    public YieldCurve(
            LocalDate valuationDate,
            List<YieldCurvePoint> points
    ) {

        if (valuationDate == null) {
            throw new IllegalArgumentException(
                    "Valuation date cannot be null"
            );
        }

        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException(
                    "Yield curve must contain at least one point"
            );
        }

        for (YieldCurvePoint point : points) {
            if (point == null) {
                throw new IllegalArgumentException(
                        "Yield curve cannot contain null points"
                );
            }
        }

        List<YieldCurvePoint> sortedPoints =
                new ArrayList<>(points);

        sortedPoints.sort(
                Comparator.comparing(
                        YieldCurvePoint::getMaturityDate
                )
        );

        LocalDate previousDate = valuationDate;

        for (YieldCurvePoint point : sortedPoints) {

            if (!point.getMaturityDate().isAfter(previousDate)) {
                throw new IllegalArgumentException(
                        "Yield curve maturity dates must be after valuation date and unique"
                );
            }

            previousDate = point.getMaturityDate();
        }

        this.valuationDate = valuationDate;
        this.points = List.copyOf(sortedPoints);
    }

    public LocalDate getValuationDate() {
        return valuationDate;
    }

    public List<YieldCurvePoint> getPoints() {
        return points;
    }

    public BigDecimal getYieldForDate(LocalDate targetDate) {

        if (targetDate == null) {
            throw new IllegalArgumentException(
                    "Target date cannot be null"
            );
        }

        if (!targetDate.isAfter(valuationDate)) {
            throw new IllegalArgumentException(
                    "Target date must be after valuation date"
            );
        }

        // Exact maturity match.
        for (YieldCurvePoint point : points) {

            if (point.getMaturityDate().equals(targetDate)) {
                return point.getAnnualYield();
            }
        }

        // Target date is earlier than the first curve point.
        if (targetDate.isBefore(points.get(0).getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Target date is before the first available curve point"
            );
        }

        // Target date is beyond the last curve point.
        YieldCurvePoint lastPoint =
                points.get(points.size() - 1);

        if (targetDate.isAfter(lastPoint.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Target date is beyond the last available curve point"
            );
        }

        // Find the two surrounding points.
        for (int i = 0; i < points.size() - 1; i++) {

            YieldCurvePoint first = points.get(i);
            YieldCurvePoint second = points.get(i + 1);

            LocalDate firstDate = first.getMaturityDate();
            LocalDate secondDate = second.getMaturityDate();

            if (targetDate.isAfter(firstDate)
                    && targetDate.isBefore(secondDate)) {

                long totalDays = ChronoUnit.DAYS.between(
                        firstDate,
                        secondDate
                );

                long elapsedDays = ChronoUnit.DAYS.between(
                        firstDate,
                        targetDate
                );

                BigDecimal fraction = BigDecimal.valueOf(elapsedDays)
                        .divide(BigDecimal.valueOf(totalDays), MC);

                BigDecimal yieldDifference =
                        second.getAnnualYield()
                                .subtract(first.getAnnualYield());

                return first.getAnnualYield().add(
                        fraction.multiply(yieldDifference, MC),
                        MC
                );
            }
        }

        throw new IllegalStateException(
                "Unable to interpolate yield"
        );
    }
}
