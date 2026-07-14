# PIT Mutation Testing Benchmark

Synthetic enterprise Java repository designed to **maximize PIT (PITest) mutation opportunities** and emit rich mutation metrics for downstream pipeline validation.

This is **not** a production business application. Code is intentionally mutation-dense with a mix of strong and weak tests to produce varied mutation scores (killed, survived, timed out, no coverage).

## Requirements

| Component | Version |
|-----------|---------|
| Java | 21 |
| Maven | 3.9+ |
| JUnit | 5 |
| PIT | 1.17.1 |
| JaCoCo | 0.8.12 |

## Repository Statistics

| Metric | Count |
|--------|-------|
| Maven modules | 5 |
| Production Java classes | ~482 |
| Unit test classes | 640+ |
| Production lines of code | ~48,500 |
| Total Java lines | ~100,000 |

## Module Structure

```
pit-mutation-benchmark/
├── pit-core/        # utility, validation, currency, auth, audit
├── pit-domain/      # customer, order, invoice, inventory, payment, shipping
├── pit-services/    # tax, discount, pricing, notification, reporting
├── pit-workflow/    # workflow, scheduler, state, command, chain
└── pit-analytics/   # analytics, aggregation, metrics, dashboard, export
```

Each module uses a deep package hierarchy:

```
com.benchmark.pit.<module>.<domain>.impl
com.benchmark.pit.<module>.<domain>.api
com.benchmark.pit.<module>.<domain>.exception
com.benchmark.pit.<module>.patterns.*
```

## Design Patterns Included

- Factory, Strategy, Builder, Decorator, Observer
- Template Method, Chain of Responsibility, Command, State

## Mutation Opportunities

Arithmetic, conditionals, boolean expressions, negations, loops, switch expressions, boundaries, null handling, collections, streams, lambdas, returns, increments, comparisons, BigDecimal math, dates, enums, Optional, recursion, exception handling, inheritance, interfaces, generics.

## Build Commands

```bash
# Compile and run all unit tests
mvn clean test

# Generate JaCoCo coverage reports (per module)
mvn clean verify

# Run PIT mutation testing on all modules
mvn pitest:mutationCoverage

# Or use the pitest profile
mvn clean verify -Ppitest
```

### Windows (PowerShell)

```powershell
mvn clean test
mvn pitest:mutationCoverage
```

## PIT Report Locations

After running PIT, reports are generated per module:

| Format | Path |
|--------|------|
| HTML | `pit-<module>/target/pit-reports/index.html` |
| XML | `pit-<module>/target/pit-reports/mutations.xml` |
| CSV | `pit-<module>/target/pit-reports/mutations.csv` |

Example paths:

- `pit-core/target/pit-reports/index.html`
- `pit-domain/target/pit-reports/mutations.xml`
- `pit-services/target/pit-reports/mutations.csv`
- `pit-workflow/target/pit-reports/index.html`
- `pit-analytics/target/pit-reports/index.html`

## JaCoCo Report Locations

- `pit-<module>/target/site/jacoco/index.html`

## PIT Configuration Highlights

Configured in parent `pom.xml`:

- **Mutators**: ALL (no suppressions, no exclusions)
- **JUnit 5 plugin**: pitest-junit5-plugin
- **Output formats**: HTML, XML, CSV
- **Mutation threshold**: 40%
- **Coverage threshold**: 70%
- **Threads**: 4
- **Timeout factor**: 1.25
- **Timeout constant**: 4000ms
- **Verbose logging**: enabled
- **Target classes**: `com.benchmark.pit.*`
- **Target tests**: `com.benchmark.pit.*`

## Test Strategy

- **Strong tests** (~2/3): boundary values, parameterized tests, exception paths, mutation-killing assertions
- **Weak tests** (~1/3): happy-path only with minimal assertions — intentionally allows surviving mutants

## Regenerating Sources

```bash
python tools/generate_benchmark.py
```

## Expected PIT Output Metrics

A single module run (`pit-core`) produces output similar to:

| Metric | Example Value |
|--------|---------------|
| Total mutations | ~29,000+ |
| Killed | ~13,000+ |
| Survived | ~5,000+ |
| No coverage | ~8,000+ |
| Mutation score | ~46% |
| Line coverage (mutated classes) | ~72% |

The repository naturally produces PIT output suitable for deriving:

- Mutation Score
- Killed / Survived / Timed out / No coverage counts
- Line coverage vs mutation coverage
- Per-class and per-package mutation breakdown

No metrics are hardcoded in this repository — only raw PIT report data is emitted.

## Cross-Platform Notes

- Uses standard Maven layout — builds on Windows, Linux, and macOS
- Requires JDK 21 (`JAVA_HOME` must point to JDK 21)
- File paths in this README use forward slashes; Maven handles platform paths automatically
