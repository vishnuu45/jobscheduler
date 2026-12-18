# System Architecture

This document describes the actual implemented architecture of the **Job Shop Scheduling Optimization System** based on the Java Spring Boot codebase.

## Architectural Pattern

The application follows a classic **Spring Boot MVC (Model–View–Controller)** layered architecture with server-side **Thymeleaf** rendering, **HttpSession** state management across multi-page navigation, and client-side **Chart.js** visualizations.

```mermaid
flowchart TD
    U["User Browser"] -->|"GET / , /input"| HC["HomeController"]
    U -->|"POST /run (dataset or blank)"| HC
    HC -->|"isPaperDataset() / parseCustomInput() / loadDefaultDataset()"| DL["DatasetLoader"]
    DL -->|"List&lt;Job&gt; + List&lt;Operation&gt;"| HC
    HC -->|"schedule(jobs)"| FCFS["FCFSScheduler"]
    HC -->|"schedule(jobs)"| EGA["EnhancedGA (Thread-safe Solver)"]
    FCFS -->|"Metrics + Gantt + Workload"| HC
    EGA -->|"Metrics + Gantt + Convergence + Workload"| HC
    HC -->|"Store results in HttpSession &amp; Model"| TV["Thymeleaf Views"]
    TV -->|"comparison.html / paper-comparison.html / gantt.html / theory.html"| U
    U -->|"GET /api/compare"| HC
    HC -->|"compareAllAlgorithms()"| CS["ComparisonService"]
    CS -->|"loadLA01Dataset()"| DL
    CS -->|"scheduleResult()"| FCFS
    CS -->|"scheduleResult()"| BPGA["BasePaperGA"]
    CS -->|"scheduleResult()"| EGA
    CS -->|"ScheduleResult + ComparisonMetric"| HC
    U -->|"GET /health"| HC
    HC -.->|"Validation &amp; Runtime Errors"| GEH["GlobalExceptionHandler"]
```

## Package Layout

| Package | Class | Responsibility |
| :--- | :--- | :--- |
| `com.project.jobscheduler` | `JobschedulerApplication` | Spring Boot entrypoint (`@SpringBootApplication`), logs resolved server port. |
| `com.project.jobscheduler.controller` | `HomeController` | Web MVC routes (`/`, `/input`, `/run`, `/comparison`, `/gantt`, `/paper-comparison`, `/theory`), health check (`/health`), and JSON API (`/api/compare`). |
| `com.project.jobscheduler.controller` | `GlobalExceptionHandler` | `@ControllerAdvice` handling `IllegalArgumentException` and unexpected runtime errors cleanly back to `input.html`. |
| `com.project.jobscheduler.model` | `Job` | Job entity holding `id`, `operations`, `dueDate`, `releaseTime`, `priority`, and `getTotalProcessingTime()`. |
| `com.project.jobscheduler.model` | `Operation` | Single machine operation holding `machineId`, `processingTime`, `startTime`, and `endTime`. |
| `com.project.jobscheduler.model` | `ScheduleResult` | Structured result model holding `makespan`, `penalty`, `loadImbalance`, `meanFlowTime`, `meanTardiness`, `maxTardiness`, `tardyJobs`, `utilization`, `computationTime`, `ganttData`, `convergenceData`, `machineWorkloadData`, and `boxPlotData`, plus `ScheduleResult.fromMap(...)`. |
| `com.project.jobscheduler.model` | `ComparisonMetric` | Comparison row comparing FCFS, Paper GA, and Enhanced GA with percentage improvement calculation (`higherIsBetter` aware). |
| `com.project.jobscheduler.service` | `DatasetLoader` | Loads default `12x6` paper dataset (`loadDefaultDataset()`), `10x5` Lawrence `LA01` benchmark (`loadLA01Dataset()`), parses/validates custom input (`parseCustomInput()`), detects paper signature (`isPaperDataset()`), and exposes reference values (`getPaperResult()`). |
| `com.project.jobscheduler.service` | `FCFSScheduler` | First-Come, First-Served baseline scheduler returning metrics, machine workloads, and Gantt data. |
| `com.project.jobscheduler.service` | `EnhancedGA` | Multi-objective Genetic Algorithm using a per-invocation `Solver` instance for thread safety. |
| `com.project.jobscheduler.service` | `BasePaperGA` | Provides base paper benchmark metrics (`666.0` makespan, etc.) for `ComparisonService`. |
| `com.project.jobscheduler.service` | `ComparisonService` | Orchestrates FCFS, BasePaperGA, and EnhancedGA over `LA01` and returns structured comparison payloads. |

## HTTP Endpoints

| Method | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Landing page (`index.html`) |
| `GET` | `/input` | Dataset entry form (`input.html`) |
| `POST` | `/run` | Parses dataset, executes FCFS & Enhanced GA, stores results in `HttpSession`, renders `comparison.html` |
| `GET` | `/comparison` | Re-renders `comparison.html` from `HttpSession` (redirects to `/input` if no session exists) |
| `GET` | `/gantt?algo=ga\|fcfs` | Dedicated Gantt table & visual timeline (`gantt.html`) |
| `GET` | `/paper-comparison` | Compares Enhanced GA against Tarigan et al. (2025) Table 4 when the `12x6` paper dataset is active; otherwise redirects to `/theory` |
| `GET` | `/theory` | Displays computed dataset results alongside algorithm theory and fitness equations (`theory.html`) |
| `GET` | `/api/compare` | JSON endpoint returning `ComparisonService.compareAllAlgorithms()` |
| `GET` | `/health` | JSON health check returning `{"status":"UP","service":"jobscheduler"}` |

## Runtime & Container Architecture

- **Web Server:** Embedded Apache Tomcat (`spring-boot-starter-web` 2.7.18), bound to `0.0.0.0` on `${PORT:10000}`.
- **Reverse Proxy Support:** `server.forward-headers-strategy=framework` enabled for Render's HTTPS proxy.
- **Static Assets:** Served from `classpath:/static/` (`/css/style.css`, `/js/charts.js`) and WebJars (`/webjars/bootstrap/5.3.3`, `/webjars/jquery/3.7.1`, `/webjars/chartjs/3.9.1`, `/webjars/font-awesome/6.5.1`). Chart.js `4.4.0` is loaded via jsDelivr CDN in `comparison.html` and `paper-comparison.html`.
- **Container:** Multi-stage Docker build (`maven:3.9-eclipse-temurin-11` -> `eclipse-temurin:11-jre`) with `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`.
