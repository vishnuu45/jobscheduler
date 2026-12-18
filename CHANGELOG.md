# Changelog

All notable changes to the **Job Shop Scheduling Optimization System** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-18

### Added
- **Landing & Workflow UI**: Thymeleaf pages for landing (`/`), dataset input (`/input`), algorithm comparison dashboard (`/comparison`), paper comparison (`/paper-comparison`), theoretical analysis (`/theory`), and dedicated Gantt view (`/gantt`).
- **Scheduling Engines**:
  - `FCFSScheduler`: First-Come, First-Served baseline scheduler with makespan, penalty (tardiness), load imbalance, flow time, utilization, and Gantt generation.
  - `EnhancedGA`: Genetic Algorithm for Job Shop Scheduling using population size `100`, `200` generations, tournament selection (`k = 3`), multiset-preserving Order Crossover (`jssp_OX`, rate `0.8`), adaptive mutation (`0.10 -> 0.05`), SPT smart initialization (`10%` seeds), stagnation restart (`40` flat generations), and iterated swap local search.
  - `BasePaperGA` & `ComparisonService`: Structured algorithm comparison against Lawrence `LA01` (`10x5`) and Tarigan et al. (2025) (`12x6`) reference benchmarks via `ScheduleResult` and `ComparisonMetric`.
- **Dataset Support (`DatasetLoader`)**: Auto-loads the 12x6 dataset (Tarigan et al., 2025) when input is blank, parses space- or comma-delimited custom datasets with strict validation, and provides `loadLA01Dataset()` for `10x5` benchmark comparisons.
- **Health & JSON Endpoints**: `/health` endpoint for Render health monitoring and `/api/compare` JSON comparison endpoint.
- **Error Handling**: Global exception handling via `GlobalExceptionHandler` for invalid dataset inputs and unexpected errors.
- **Automated Tests**: JUnit 5 service tests (`JobSchedulerServiceTests`) and Spring MockMvc integration tests (`HomeControllerIntegrationTests`).
- **Container & CI/CD**: Multi-stage Java 11 `Dockerfile` targeting Render (`PORT` environment variable, `0.0.0.0` binding) and GitHub Actions Maven CI workflow (`.github/workflows/ci.yml`).
- **Documentation & Assets**: Comprehensive `README.md`, `docs/` technical guides, governance files, social preview banner, and live application screenshots.

### Fixed
- Resolved compilation and return-type mismatches in `ComparisonService` against `DatasetLoader`, `FCFSScheduler`, `BasePaperGA`, `EnhancedGA`, and `ScheduleResult`.
- Made `EnhancedGA` thread-safe across Spring singleton calls via a per-invocation `Solver` instance.
- Restored session metrics and chart attributes on `GET /comparison` navigation.
- Fixed Bootstrap WebJar version (`5.3.3`) and Thymeleaf `colors.size()` expression in `gantt.html`.
- Removed `maven-clean-plugin` override in `pom.xml` that caused `mvn clean` failures on local Maven cache locks.
- Removed non-project stray files from the Java source tree.
