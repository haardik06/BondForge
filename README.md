# BondForge – High-Precision Bond Pricing Engine

BondForge is a Java 21 and Spring Boot REST application for high-precision bond valuation, cash-flow generation, yield-curve-based pricing, batch processing, and bond analytics.

It was developed for **Yubi Engineering Campus Challenge – Problem 1: High-Precision Bond Pricing Engine**.

## Key Features

- **Bond valuation:** Calculates present value using flat annual market yields.
- **Yield-curve pricing:** Supports Treasury market-data-based pricing with linear interpolation between available maturity points.
- **Cash-flow generation:** Generates coupon and principal payment schedules.
- **Accrued interest:** Calculates accrued interest and returns clean and dirty prices.
- **Day-count conventions:** Supports configurable day-count calculations.
- **Ex-coupon handling:** Supports simplified date-based ex-coupon treatment.
- **Batch pricing:** Supports batches of up to 100 bonds, with sequential processing for smaller batches and parallel processing for larger batches.
- **Bond sensitivity analytics:** Calculates Macaulay duration, modified duration, and convexity.
- **Yield-shock analysis:** Compares actual repriced values with duration-convexity estimates across yield scenarios.
- **Demand elasticity:** Calculates price elasticity of demand using the midpoint (arc elasticity) method.
- **API validation and error handling:** Provides structured responses for invalid requests and pricing errors.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven Wrapper |
| Numerical calculations | BigDecimal, DECIMAL128 |
| High-precision mathematics | Big-Math 2.3.2 |
| Testing | JUnit and Mockito |
| API | Spring MVC REST |
| Containerization | Docker multi-stage build |

## Architecture

The application follows a layered architecture:

- **Controllers:** Expose REST endpoints and handle HTTP requests.
- **DTOs:** Transfer and validate request and response data.
- **Core domain:** Represents bonds, cash flows, day-count conventions, and yield curves.
- **Pricing services:** Coordinate cash-flow generation, accrued-interest calculation, and bond valuation.
- **Analytics module:** Calculates duration, convexity, yield-shock scenarios, and demand elasticity.
- **Market-data provider:** Retrieves Treasury market observations for curve-based pricing.

Intermediate calculations use `BigDecimal` with `MathContext.DECIMAL128`. Final monetary prices are rounded to two decimal places using HALF_UP rounding.

## Running the Application

### Prerequisites

- Docker Desktop or a compatible Docker Engine.
- Windows PowerShell for the supplied launcher.

### One-command execution

Clone the repository:

```powershell
git clone https://github.com/haardik06/BondForge.git
cd BondForge
```

Run:

```powershell
.\run.ps1
```

Alternatively:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

The script:

1. Removes the previous container named `bondforge`, if present.
2. Builds the Docker image.
3. Starts the application on port 8080.
4. Waits for the pricing API to become available.
5. Sends a sample bond-pricing request.
6. Prints the calculated price and number of cash flows.

A successful sample execution returned:

- Calculated price: `10415.99`
- Cash flows returned: `10`

The application is available at:

```text
http://localhost:8080
```

The Docker build skips test execution to keep packaging separate from validation. Run the complete test suite independently before submission:

```powershell
.\mvnw.cmd clean test
```

### Run without Docker

Build and test:

```powershell
.\mvnw.cmd clean test
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/bonds/price` | Flat-yield bond pricing |
| POST | `/api/bonds/price/market-data` | Treasury market-data-based pricing |
| POST | `/api/bonds/analytics/yield-shock` | Duration, convexity, and yield-shock analysis |
| POST | `/api/bonds/analytics/demand-elasticity` | Price elasticity of demand |

### Demand elasticity example

Request:

```json
{
  "initialBondPrice": 1000,
  "initialQuantityDemanded": 10000,
  "finalBondPrice": 1100,
  "finalQuantityDemanded": 8000
}
```

Example response:

```json
{
  "pricePercentageChange": 9.52380952,
  "quantityPercentageChange": -22.22222222,
  "priceElasticity": -2.33333333,
  "demandClassification": "ELASTIC"
}
```

The calculation uses midpoint percentage changes, avoiding dependence on which observation is treated as the starting point.

### Yield-shock analytics

The yield-shock endpoint calculates:

- Macaulay duration
- Modified duration
- Convexity
- Actual repriced bond values under supplied yield shocks
- Duration-convexity estimated percentage price changes

The response allows comparison between the actual repricing and the duration-convexity approximation.

## Benchmark Results

Latest application-level benchmark measurements:

| Batch size | Sequential (ms) | Parallel (ms) | Parallel throughput (bonds/sec) |
|---:|---:|---:|---:|
| 1 | 0.045 | 0.051 | 19,647.14 |
| 10 | 12.621 | 7.938 | 1,259.73 |
| 50 | 51.761 | 31.382 | 1,593.29 |
| 100 | 91.238 | 59.682 | 1,675.54 |

Sequential and parallel prices matched in the benchmark.

The results show that parallel execution benefits larger batches, while sequential execution avoids parallel-processing overhead for a single bond.

These are local application-level measurements, not JMH measurements or production load-test results. Performance depends on the machine, JVM, and runtime conditions.

## Verified Execution Environment

- Processor: AMD Ryzen 7 5800H
- Java: 21.0.12.1 LTS
- Operating system: Windows 11 Home, 64-bit
- Docker Desktop: 4.81.0
- Docker Engine: 29.6.1
- Observed Docker build after the packaging change, with base and dependency layers cached: approximately 105.6 seconds.
- Subsequent cached Docker build: approximately 0.4 seconds.

The build measurements represent different cache conditions and should not be interpreted as production deployment timings.

## Testing

Run the full test suite:

```powershell
.\mvnw.cmd clean test
```

Run the application-level pricing benchmark:

```powershell
.\mvnw.cmd -Dtest=BondPricingBenchmarkTest test
```

The test suite covers pricing calculations, cash-flow generation, day-count conventions, validation, yield-curve behaviour, batch processing, sensitivity analytics, yield shocks, and demand elasticity.

## Known Limitations

- Treasury par yields are used as discount-rate proxies; a complete bootstrapped zero-coupon spot curve is not implemented.
- Day-count and ex-coupon handling are simplified and do not cover every institutional market convention.
- Business-day calendars, settlement-date processing, and market-specific holiday adjustments are not currently implemented.
- Demand elasticity is calculated from two supplied observations; the application does not independently source historical market demand data.
- Treasury market-data pricing depends on external service availability and network connectivity.
- The benchmark is intended for comparative local evaluation, not production-capacity guarantees.
- Caching, rate limiting, and distributed batch execution are not implemented.

## Repository Structure

```text
BondForge/
├── src/
│   ├── main/
│   │   ├── java/com/finance/bondpricingengine/
│   │   │   ├── analytics/
│   │   │   ├── api/
│   │   │   ├── core/
│   │   │   └── ...
│   │   └── resources/
│   └── test/
│       └── java/
├── .dockerignore
├── .gitignore
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
├── SUBMISSION.md
└── run.ps1
```

## Candidate

- **Name:** Haardik Verma
- **Institution:** VIT Bhopal University
- **College Roll Number:** 23BAI10915
- **Challenge:** Yubi Engineering Campus Challenge – Problem 1

## Repository

https://github.com/haardik06/BondForge