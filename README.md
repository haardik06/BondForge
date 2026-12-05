# BondForge - High-Precision Bond Pricing Engine

BondForge is a stateless bond pricing REST API built using Java 21 and Spring Boot. It calculates bond prices from scheduled coupon and principal cash flows, supporting flat-yield pricing, yield-curve-based pricing, accrued interest, configurable day-count conventions, and batch processing.

The project was developed for **Yubi Engineering Campus Challenge - Problem 1: High-Precision Bond Pricing Engine**.

## Key Features

- Bond pricing using a manually supplied annual market yield.
- Dirty price, accrued interest, and clean price calculation.
- Coupon and principal cash-flow generation.
- ACT/365 Fixed, ACT/360, and 30/360 US day-count conventions.
- Annual, semi-annual, quarterly, and monthly coupon frequencies.
- Yield curve construction with linear interpolation.
- US Treasury daily yield curve data integration.
- Ex-coupon period handling.
- Batch pricing for up to 100 bonds per request.
- Adaptive sequential and parallel batch execution.
- Input validation and edge-case handling.
- Automated unit, integration, and controller tests.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build tool | Maven 3.10.2 |
| Dependency management | Maven Wrapper 3.3.4 |
| Precision arithmetic | Big-Math 2.3.2 |
| Testing | JUnit and Mockito |
| API | Spring MVC REST |
| Containerization | Docker multi-stage build |

## Architecture

BondForge follows a layered architecture:

1. **API layer:** REST controllers handle incoming HTTP requests and return JSON responses.
2. **DTO layer:** Request and response objects define API data structures and validation rules.
3. **Service layer:** Coordinates bond construction, cash-flow generation, accrued-interest calculation, and pricing.
4. **Core domain layer:** Represents bonds, cash flows, yield curves, and day-count conventions.
5. **Calculation layer:** Performs coupon calculations, day-count calculations, accrued-interest calculations, and discounting.
6. **Market-data layer:** Retrieves US Treasury observations and constructs yield curves.

The application is stateless and does not require a database.

## Getting Started

### Prerequisites

- Docker Desktop or a compatible Docker Engine.
- Windows PowerShell for the supplied execution script.

### Run the application with one command

Clone the repository:

```bash
git clone https://github.com/haardik06/BondForge.git
cd BondForge
```

Execute from the repository root using PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

The script:

1. Builds the Docker image.
2. Starts the BondForge container.
3. Waits for the pricing API to become available.
4. Sends a sample bond-pricing request.
5. Displays the calculated price and returned cash-flow count.

API base URL:

`http://localhost:8080`

The container remains running after the sample request.

### Run automated tests locally

Windows:

```powershell
.\mvnw.cmd clean test
```

Run the application-level pricing benchmark:

```powershell
.\mvnw.cmd -Dtest=BondPricingBenchmarkTest test
```

## API Endpoints

### 1. Flat-yield bond pricing

**POST** `/api/bonds/price`

Calculates bond price using a user-supplied annual market yield.

Example request:

```json
{
  "faceValue": 10000,
  "annualCouponRate": 0.08,
  "paymentsPerYear": 2,
  "issueDate": "2026-01-01",
  "maturityDate": "2031-01-01",
  "annualMarketYield": 0.07,
  "dayCountConvention": "ACT_365_FIXED"
}
```

Example calculated price from the tested sample:

`10415.99`

### 2. Treasury market-data-based pricing

**POST** `/api/bonds/price/market-data`

Retrieves Treasury yield observations for the requested valuation date and constructs a yield curve for pricing.

This endpoint requires external network access to the US Treasury data service.

### 3. Batch bond pricing

**POST** `/api/bonds/price/batch`

Accepts a list of bond-pricing requests, with a maximum batch size of 100.

- Fewer than 10 bonds: sequential execution.
- 10 or more bonds: parallel execution.
- Response order: preserves input order.

## Pricing Methodology

The engine generates future coupon and principal cash flows based on the bond's coupon frequency and day-count convention.

For each eligible future cash flow, it calculates a discount factor using the applicable annual yield and coupon frequency. The present values are aggregated to obtain the dirty price.

The clean price is calculated as:

`Clean Price = Dirty Price - Accrued Interest`

Yield-curve pricing uses linear interpolation between available maturity points. Requests outside the available curve maturity range are rejected rather than extrapolated.

Intermediate calculations use `BigDecimal` with DECIMAL128 precision. Final monetary prices are rounded to two decimal places using HALF_UP rounding.

## Benchmark Results

Latest application-level benchmark run:

| Batch size | Sequential (ms) | Parallel (ms) | Parallel throughput (bonds/sec) |
|---:|---:|---:|---:|
| 1 | 0.107 | 0.126 | 7,963.31 |
| 10 | 12.983 | 8.414 | 1,188.52 |
| 50 | 45.959 | 33.190 | 1,506.49 |
| 100 | 96.005 | 63.108 | 1,584.59 |

Sequential and parallel calculations produced matching prices.

The measurements show that parallel execution benefits larger batches, while sequential execution avoids parallel-processing overhead for small requests.

These are local application-level benchmark measurements, not JMH measurements or production load-test results. Performance depends on the machine, JVM, and runtime conditions.

## Verified Execution Environment

- CPU: AMD Ryzen 7 5800H.
- CPU cores: 8 physical cores / 16 logical processors.
- RAM reported to Windows: 5.86 GB.
- Java: 21.0.12.1 LTS.
- OS: Windows 11 Home Single Language, 64-bit.
- Docker Desktop: 4.81.0.
- Docker Engine: 29.6.1.
- Clean Docker image build using `--no-cache`: approximately 145.3 seconds.
- Cached Docker build, startup, and sample API request: approximately 7.94 seconds.
- Spring Boot startup inside the container: approximately 2.733 seconds.

The clean image-build and cached execution measurements represent different workflows.

A containerized sample request completed successfully, returning a calculated price of `10415.99` and 10 cash flows.

## Engineering Decisions and Limitations

- Treasury par yields are used as discount-rate proxies. The engine does not bootstrap zero-coupon spot rates.
- Yield interpolation is performed on quoted annual yields rather than discount factors or forward rates.
- Day-count and ex-coupon calculations are simplified and do not implement every institutional market convention.
- Business-day calendars, settlement-date processing, and market-specific holiday adjustments are not currently implemented.
- Treasury market-data pricing depends on external service availability and network connectivity.
- The benchmark is intended for comparative local evaluation, not production-capacity guarantees.

## Repository Structure

```text
BondForge/
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   └── java/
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

## License

This repository was developed as an engineering challenge submission.