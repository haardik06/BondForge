# Submission Header: Problem 1 - High-Precision Bond Pricing Engine

**Candidate Name:** Haardik Verma  
**Institution & Roll Identifier:** VIT Bhopal University | 23BAI10915  
**GitHub Repository Link:** https://github.com/haardik06/BondForge  
**Target Commit Hash:** To be supplied separately to the coordinator after final freeze.

## 1. Problem Definition

BondForge is a stateless REST-based bond pricing engine that calculates the present value of scheduled coupon and principal cash flows. It supports flat-yield pricing, yield-curve-based pricing, accrued interest, clean and dirty prices, configurable day-count conventions, ex-coupon handling, and batch pricing.

## 2. Solution Approach

Users submit bond details through JSON API requests. The engine validates inputs, generates future cash flows, discounts them using either a flat annual yield or an interpolated yield curve, and returns dirty price, accrued interest, clean price, and cash flows.

Java BigDecimal with DECIMAL128 intermediate precision is used to reduce floating-point errors. Batch requests support up to 100 bonds. Requests containing fewer than 10 bonds execute sequentially; larger batches use parallel processing.

## 3. User Interface Design

The interface is a REST API rather than a graphical application. It provides endpoints for flat-yield pricing, Treasury market-data-based pricing, and batch pricing. JSON requests and responses support integration with API clients such as Postman.

## 4. System Architecture & Technical Approach

The application follows a layered Spring Boot architecture:
- Controllers handle HTTP requests and responses.
- DTOs validate and transfer request data.
- Core domain classes represent bonds, cash flows, day-count conventions, and yield curves.
- Services coordinate cash-flow generation, accrued-interest calculation, and pricing.
- A Treasury market-data provider retrieves daily Treasury observations.

Yield-curve rates are linearly interpolated by elapsed calendar days between available maturity points. Present values are calculated by discounting eligible future cash flows and summing them.

## 5. Invariants, Concurrency & Edge Conditions

Validation covers positive face value, supported coupon frequencies, valid dates, non-negative coupon rates, non-empty cash flows, strictly increasing payment dates, unique yield-curve maturities, and valid discount bases. Automated tests cover invalid inputs, yield-curve boundaries, batch-size limits, and response ordering. Batch processing uses stateless pricing components and preserves input order.

## 6. Empirical Benchmarks & Performance Metrics

An application-level benchmark used three warm-up rounds and five measurement rounds, with ten repetitions per measurement. On an AMD Ryzen 7 5800H system, the latest measurements were:

- Batch 1: 0.107 ms sequential; 0.126 ms parallel.
- Batch 10: 12.983 ms sequential; 8.414 ms parallel.
- Batch 50: 45.959 ms sequential; 33.190 ms parallel.
- Batch 100: 96.005 ms sequential; 63.108 ms parallel.

Sequential and parallel prices matched. A clean Docker image build completed in approximately 145.3 seconds. A containerized sample request returned a calculated price of 10415.99 and ten cash flows. These are local measurements, not production load-test results.

## 7. Trade-Off Analysis & Scalability Limits

The implementation prioritizes deterministic calculations, modularity, and reproducible execution. Treasury par yields are used as discount-rate proxies rather than bootstrapped zero-coupon spot rates. Day-count and ex-coupon handling are simplified and do not cover every institutional market convention. At 10x batch volume, CPU contention and parallel-stream overhead may become bottlenecks; a bounded executor, request queue, and load testing would be suitable next steps. External Treasury retrieval also depends on network availability.

## 8. AI Assistance Audit Log

AI assistance was used for code review, test-case suggestions, documentation, and debugging. An initial suggestion was to use parallel streams for every batch size. Benchmarking showed that a single-bond request was slower in parallel in an earlier run (0.286 ms versus 0.080 ms sequentially). The implementation was changed to use sequential execution below ten bonds and parallel execution from ten bonds onward. Final implementation and test results were reviewed and executed locally.