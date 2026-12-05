package com.finance.bondpricingengine.core;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class BondPricingBenchmarkTest {

    private static final int WARMUP_ROUNDS = 3;
    private static final int MEASUREMENT_ROUNDS = 5;
    private static final int REPETITIONS = 10;

    private final BondPricingService pricingService =
            new BondPricingService();

    @Test
    void compareSequentialAndParallelPricing() {

        int[] batchSizes = {1, 10, 50, 100};

        System.out.println("\n========== BOND PRICING BENCHMARK ==========");
        System.out.printf(
                "%-10s %-20s %-20s %-20s%n",
                "Batch",
                "Sequential (ms)",
                "Parallel (ms)",
                "Parallel Throughput"
        );

        for (int batchSize : batchSizes) {

            List<BenchmarkBond> bonds = createBonds(batchSize);

            // Warm-up JVM and parallel processing pool.
            for (int i = 0; i < WARMUP_ROUNDS; i++) {
                measureSequential(bonds);
                measureParallel(bonds);
            }

            long sequentialTotal = 0;
            long parallelTotal = 0;

            List<BondPricingResult> sequentialResults = null;
            List<BondPricingResult> parallelResults = null;

            // Actual measurements.
            for (int i = 0; i < MEASUREMENT_ROUNDS; i++) {

                if (i % 2 == 0) {
                    Measurement sequential =
                            measureSequential(bonds);

                    Measurement parallel =
                            measureParallel(bonds);

                    sequentialTotal += sequential.elapsedNanos();
                    parallelTotal += parallel.elapsedNanos();

                    sequentialResults = sequential.results();
                    parallelResults = parallel.results();

                } else {
                    Measurement parallel =
                            measureParallel(bonds);

                    Measurement sequential =
                            measureSequential(bonds);

                    sequentialTotal += sequential.elapsedNanos();
                    parallelTotal += parallel.elapsedNanos();

                    sequentialResults = sequential.results();
                    parallelResults = parallel.results();
                }
            }

            // Both approaches must produce identical prices.
            assertEquals(
                    sequentialResults.size(),
                    parallelResults.size()
            );

            for (int i = 0; i < sequentialResults.size(); i++) {

                assertEquals(
                        0,
                        sequentialResults.get(i)
                                .getDirtyPrice()
                                .compareTo(
                                        parallelResults.get(i)
                                                .getDirtyPrice()
                                ),
                        "Price mismatch at index " + i
                );
            }

            double averageSequentialMs =
                    sequentialTotal / (double) MEASUREMENT_ROUNDS
                            / REPETITIONS / 1_000_000.0;

            double averageParallelMs =
                    parallelTotal / (double) MEASUREMENT_ROUNDS
                            / REPETITIONS / 1_000_000.0;

            double throughput =
                    batchSize / (averageParallelMs / 1000.0);

            System.out.printf(
                    Locale.ROOT,
                    "%-10d %-20.3f %-20.3f %-20.2f bonds/sec%n",
                    batchSize,
                    averageSequentialMs,
                    averageParallelMs,
                    throughput
            );
        }

        System.out.println("All sequential and parallel prices match.");
        System.out.println("============================================\n");
    }

    private Measurement measureSequential(
            List<BenchmarkBond> bonds
    ) {

        long start = System.nanoTime();

        List<BondPricingResult> results = List.of();

        for (int i = 0; i < REPETITIONS; i++) {
            results = bonds.stream()
                    .map(this::priceBond)
                    .toList();
        }

        long elapsed = System.nanoTime() - start;

        return new Measurement(elapsed, results);
    }

    private Measurement measureParallel(
            List<BenchmarkBond> bonds
    ) {

        long start = System.nanoTime();

        List<BondPricingResult> results = List.of();

        for (int i = 0; i < REPETITIONS; i++) {
            results = bonds.parallelStream()
                    .map(this::priceBond)
                    .toList();
        }

        long elapsed = System.nanoTime() - start;

        return new Measurement(elapsed, results);
    }

    private BondPricingResult priceBond(BenchmarkBond input) {

        return pricingService.priceBond(
                input.bond(),
                input.marketYield()
        );
    }

    private List<BenchmarkBond> createBonds(int count) {

        List<BenchmarkBond> bonds = new ArrayList<>();

        LocalDate issueDate = LocalDate.of(2026, 1, 1);

        int[] frequencies = {1, 2, 4, 12};

        DayCountConvention[] conventions = {
                DayCountConvention.ACT_365_FIXED,
                DayCountConvention.ACT_360,
                DayCountConvention.THIRTY_360_US
        };

        for (int i = 0; i < count; i++) {

            int frequency = frequencies[i % frequencies.length];

            BigDecimal faceValue =
                    BigDecimal.valueOf(10000L + (i * 1000L));

            BigDecimal couponRate =
                    BigDecimal.valueOf(0.05 + (i % 6) * 0.005);

            BigDecimal marketYield =
                    BigDecimal.valueOf(0.045 + (i % 5) * 0.005);

            LocalDate maturityDate =
                    issueDate.plusYears(2 + (i % 9));

            DayCountConvention convention =
                    conventions[i % conventions.length];

            Bond bond = new Bond(
                    faceValue,
                    couponRate,
                    frequency,
                    issueDate,
                    maturityDate,
                    convention
            );

            bonds.add(new BenchmarkBond(bond, marketYield));
        }

        return bonds;
    }

    private record BenchmarkBond(
            Bond bond,
            BigDecimal marketYield
    ) {}

    private record Measurement(
            long elapsedNanos,
            List<BondPricingResult> results
    ) {}
}
