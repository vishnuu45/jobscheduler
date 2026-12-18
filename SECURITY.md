# Security Policy

## Supported Versions

The following version of the Job Shop Scheduling Optimization System is currently supported with security and maintenance updates:

| Version | Supported |
| :--- | :--- |
| `1.0.0` (`main` branch) | Yes |

## Reporting a Vulnerability

If you discover a security vulnerability in this repository or its live deployment (`https://jobscheduler-1.onrender.com`), please **do not** disclose it publicly in an issue before coordinating with the maintainer.

Instead:
1. Open a private vulnerability report via GitHub Security Advisories on `https://github.com/vishnuu45/jobscheduler/security/advisories` (if enabled), or
2. Contact the maintainer **@vishnuu45** directly via GitHub (`https://github.com/vishnuu45`) with:
   - A clear description of the vulnerability and affected file/endpoint
   - Steps to reproduce or a minimal proof of concept
   - Potential impact and any suggested remediation

You can expect an acknowledgment within a reasonable timeframe as this is an actively maintained academic/portfolio project.

## Security Practices in This Project

- No database credentials, API keys, or private tokens are stored in source control.
- All user dataset inputs are validated in `DatasetLoader` before scheduling execution.
- Unexpected exceptions are handled centrally by `GlobalExceptionHandler`.
- Dependencies are managed via Maven (`pom.xml`) and tested through GitHub Actions CI.
