# Submission Header: Problem 1 – High-Precision Bond Pricing Engine

**Candidate Name:** Haardik Verma  
**Institution & Roll Identifier:** VIT Bhopal University | 23BAI10915  
**GitHub Repository Link:** https://github.com/haardik06/BondForge  
**Target Commit Hash:** Final frozen commit SHA to be provided with the submission.

## 1. Problem Definition

BondForge is a stateless REST-based bond pricing engine that calculates the present value of scheduled coupon and principal cash flows. It supports flat-yield pricing, Treasury market-data-based pricing, accrued interest, clean and dirty prices, configurable day-count conventions, ex-coupon handling, batch pricing, and bond analytics.

## 2. Solution Approach

Users submit bond details through JSON API requests. The engine validates inputs, generates future cash flows, and discounts them using either a flat annual market yield or an interpolated Treasury yield curve.

Java BigDecimal with DECIMAL128 intermediate precision reduces floating-point errors. Final monetary values are rounded to two decimal places. Batch requests support up to 100 bonds. Batches smaller than 10 execute sequentially; batches of 10 or more use parallel processing.

Additional analytics include Macaulay duration, modified duration, convexity, yield-shock repricing, and price elasticity of demand using the midpoint method.

## 3. UI Design

The interface is a REST API rather than a graphical application. JSON endpoints support flat-yield pricing, Treasury market-data pricing, yield-shock analytics, and demand-elasticity calculations. API clients such as Postman can be used for interaction and verification.

## 4. System Architecture & Technical Approach

The application follows a layered Spring Boot architecture:
- Controllers handle HTTP requests and responses.
- DTOs validate and transfer request data.
- Core domain classes represent bonds, cash flows, day-count conventions, and yield curves.
- Services coordinate cash-flow generation, accrued-interest calculation, and pricing.
- Analytics components calculate sensitivity, yield-shock scenarios, and demand elasticity.
- A Treasury market-data provider retrieves daily Treasury observations.

Yield-curve rates are linearly interpolated by elapsed calendar days between available maturity points. Present values are calculated by discounting eligible future cash flows and summing them.

## 5. Invariants, Concurrency & Edge Conditions

Validation covers positive face value, supported coupon frequencies, valid dates, non-negative coupon rates, non-empty cash flows, strictly increasing payment dates, unique yield-curve maturities, and valid discount bases. Automated tests cover invalid inputs, yield-curve boundaries, batch-size limits, analytics calculations, and response ordering. Batch processing uses stateless pricing components and preserves input order.

## 6. Empirical Benchmarks & Performance Metrics

The latest application-level benchmark was run on an AMD Ryzen 7 5800H system:

| Batch size | Sequential (ms) | Parallel (ms) |
|---:|---:|---:|
| 1 | 0.045 | 0.051 |
| 10 | 12.621 | 7.938 |
| 50 | 51.761 | 31.382 |
| 100 | 91.238 | 59.682 |

Sequential and parallel prices matched. Parallel execution reduced measured time by approximately 37.1%, 39.4%, and 34.6% for batch sizes 10, 50, and 100 respectively. A Docker build with base and dependency layers cached completed in approximately 105.6 seconds after the packaging change. The one-command launcher successfully returned a sample calculated price of 10415.99 and ten cash flows. These are local measurements, not production load-test results.

## 7. Trade-Off Analysis & Scalability Limits

The implementation prioritizes deterministic calculations, modularity, and reproducible execution. Treasury par yields are used as discount-rate proxies rather than bootstrapped zero-coupon spot rates. Day-count and ex-coupon handling are simplified and do not cover every institutional market convention. Demand elasticity uses two supplied observations and does not independently retrieve historical demand data. At higher batch volumes, CPU contention and parallel-processing overhead may become bottlenecks; a bounded executor, request queue, and load testing would be suitable next steps. External Treasury retrieval also depends on network availability.

## 8. AI Assistance Audit Log

AI assistance was used for code review, test-case suggestions, documentation, and debugging. During analytics development, an initial AI-generated suggestion assumed that `BondPricer.calculatePrice` returned a result object. Inspection of the existing method signature showed that it actually returns `BigDecimal`. The integration was corrected to use the existing return type and preserve the established pricing API. The corrected implementation was then tested. AI-generated suggestions were reviewed against the actual source code rather than accepted without verification.