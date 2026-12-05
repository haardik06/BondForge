package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DayCountCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal calculateYearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention
    ) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date cannot be null"
            );
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date"
            );
        }

        if (convention == null) {
            throw new IllegalArgumentException(
                    "Day-count convention cannot be null"
            );
        }

        return switch (convention) {

            case ACT_365_FIXED -> {
                long actualDays = ChronoUnit.DAYS.between(
                        startDate, endDate
                );

                yield BigDecimal.valueOf(actualDays).divide(
                        BigDecimal.valueOf(365),
                        MC
                );
            }

            case ACT_360 -> {
                long actualDays = ChronoUnit.DAYS.between(
                        startDate, endDate
                );

                yield BigDecimal.valueOf(actualDays).divide(
                        BigDecimal.valueOf(360),
                        MC
                );
            }

            case THIRTY_360_US -> calculateThirty360US(
                    startDate, endDate
            );
        };
    }

    private BigDecimal calculateThirty360US(
            LocalDate startDate,
            LocalDate endDate
    ) {

        int startDay = startDate.getDayOfMonth();
        int startMonth = startDate.getMonthValue();
        int startYear = startDate.getYear();

        int endDay = endDate.getDayOfMonth();
        int endMonth = endDate.getMonthValue();
        int endYear = endDate.getYear();

        if (startDate.getMonthValue() == 2 &&
                startDate.getDayOfMonth() == startDate.lengthOfMonth()) {
            startDay = 30;
        }

        if (endDate.getMonthValue() == 2 &&
                endDate.getDayOfMonth() == endDate.lengthOfMonth() &&
                startDay == 30) {
            endDay = 30;
        }

        if (startDay == 31) {
            startDay = 30;
        }

        if (endDay == 31 && startDay == 30) {
            endDay = 30;
        }

        long dayCount = (long) (endYear - startYear) * 360
                + (endMonth - startMonth) * 30L
                + (endDay - startDay);

        return BigDecimal.valueOf(dayCount).divide(
                BigDecimal.valueOf(360),
                MC
        );
    }
}
