# Contributing to Job Shop Scheduling Optimization System

Thank you for your interest in contributing to the **Job Shop Scheduling Optimization System**!

## Code of Conduct

All contributors and participants are expected to follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Getting Started

1. **Fork the repository** on GitHub: https://github.com/vishnuu45/jobscheduler
2. **Clone your fork locally:**
   ```bash
   git clone https://github.com/<your-username>/jobscheduler.git
   cd jobscheduler
   ```
3. **Create a feature branch from `main`:**
   ```bash
   git checkout -b feat/your-feature-name
   ```

## Development Requirements

- **Java:** JDK 11+ (`pom.xml` targets Java 11)
- **Build Tool:** Apache Maven 3.9+ (or use the included `./mvnw` / `mvnw.cmd`)
- **Optional:** Docker for container build verification

## Making Changes

1. Keep changes focused and aligned with the existing Spring Boot MVC architecture (`controller`, `model`, `service`, `templates`).
2. Preserve existing scheduling algorithm behavior and mathematical formulas unless fixing a verified bug.
3. Do not commit secrets, `.env` files, IDE workspace files, or `target/` build artifacts.
4. Add or update JUnit/MockMvc tests in `src/test/java/com/project/jobscheduler/` for any code changes.

## Local Verification Checklist

Before opening a Pull Request, run:

```bash
./mvnw clean package
```

On Windows:

```powershell
.\mvnw.cmd clean package
```

Confirm that:
- All compilation checks pass with zero errors.
- All unit and integration tests pass (`Tests run` with `0` failures and `0` errors).
- Documentation links and Markdown formatting remain valid.

## Pull Request Process

1. Push your branch to your fork.
2. Open a Pull Request targeting the `main` branch of `vishnuu45/jobscheduler`.
3. Provide a clear summary of the problem solved, design choices, and test results.
4. Wait for the GitHub Actions CI workflow (`.github/workflows/ci.yml`) to pass before merge.
