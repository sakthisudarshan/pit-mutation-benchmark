# PIT Mutation Testing Benchmark

Synthetic enterprise Java repository whose **only purpose** is to validate PIT (PITest) mutation testing execution and maximize mutation evidence for downstream metric derivation.

This is **not** a demo application, **not** a CRUD app, and **not** a production system. It is a mutation-dense benchmark designed so PIT emits rich HTML/XML/CSV reports consumed by external metric pipelines.

## Downstream Taxonomy Metrics

PIT reports from this repository feed derivation of:

**Technique:** Mutation Score

**Classifications:**
- Fault Detection Capability
- Test Coverage Quality Validation
- Test Case Improvement Identification
- Edge Case Detection

**Metrics:**
- Logic Error Sensitivity
- Test Rigor Assessment
- Weak Spot Localization
- Boundary Mutant Analysis

No metric values are hardcoded in this repository — only raw PIT/JaCoCo output is produced.

## Technology Stack

| Component | Version |
|-----------|---------|
| Java | 21 |
| Maven | 3.9+ |
| JUnit | 5.11.4 |
| AssertJ | 3.27.3 |
| Mockito | 5.14.2 |
| PITest | 1.17.1 |
| JaCoCo | 0.8.12 |

## Repository Scale

| Metric | Count |
|--------|-------|
| Maven modules | 5 |
| Production classes | 350+ |
| Unit test classes | 625+ |
| Unit test methods | 4,400+ |
| Production LOC | ~52,000 |
| Deep packages | 20+ |

## Business Modules

| Module | Domains |
|--------|---------|
| `pit-core` | Utilities, Validation, Currency, Authentication, Authorization |
| `pit-domain` | Customer, Employee, Product, Inventory, Warehouse |
| `pit-services` | Order, Invoice, Pricing, Promotion, Discount |
| `pit-workflow` | Tax, Shipping, Payment, Refund, Notification |
| `pit-analytics` | Audit, Reporting, Analytics, Scheduler, Workflow |

## Mutation Opportunities

Arithmetic, comparisons, booleans, negations, returns, BigDecimal math, dates, switch expressions, nested if/else, loops, streams, lambdas, Optional, enums, collections, recursion, inheritance, generics, exception handling, null handling, regex validation, boundary validation.

## Test Strategy

Every production class has **exhaustive** tests designed to **kill mutants**:

- Parameterized boundary tests (age: 17/18/19/64/65/66, quantity: 0/1/999/1000/1001)
- Exception path coverage
- Null/empty/blank edge cases
- AssertJ fluent assertions
- Mockito integration tests
- No weak tests, no disabled tests, no empty tests, no TODOs

## Build Commands

```bash
# Prerequisites: JDK 21, Maven 3.9+

# Compile and run all unit tests
mvn clean test

# Generate JaCoCo coverage (HTML + XML + CSV)
mvn clean verify

# Run PIT mutation testing (all modules)
mvn pitest:mutationCoverage

# Or use the pitest profile
mvn clean verify -Ppitest
```

### Windows (PowerShell)

```powershell
mvn clean test
mvn pitest:mutationCoverage
```

## Report Locations

### PIT Reports (per module)

| Format | Path |
|--------|------|
| HTML | `pit-<module>/target/pit-reports/index.html` |
| XML | `pit-<module>/target/pit-reports/mutations.xml` |
| CSV | `pit-<module>/target/pit-reports/mutations.csv` |
| Line coverage | `pit-<module>/target/pit-reports/linecoverage.xml` |

### JaCoCo Reports (per module)

| Format | Path |
|--------|------|
| HTML | `pit-<module>/target/site/jacoco/index.html` |
| XML | `pit-<module>/target/site/jacoco/jacoco.xml` |
| CSV | `pit-<module>/target/site/jacoco/jacoco.csv` |

## PIT Configuration

- **Mutators:** ALL (no exclusions, no suppressions)
- **JUnit 5 plugin:** enabled
- **Output:** HTML, XML, CSV
- **Mutation threshold:** 75%
- **Coverage threshold:** 85%
- **Threads:** 4
- **Timeout factor:** 1.25 / constant 4000ms
- **Verbose logging:** enabled
- **Target classes:** `com.benchmark.pit.*`
- **History:** `pit-history.txt`

## Regenerating Sources

```bash
python tools/generate_benchmark.py
```

## Design Patterns

Factory, Strategy, Builder, Decorator, Observer, Template Method, Chain of Responsibility, Command, State.

## Cross-Platform

Standard Maven layout — builds on Windows, Linux, and macOS with JDK 21.
