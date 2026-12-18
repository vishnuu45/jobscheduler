<div align="center">

<img src="assets/social-preview.png" alt="Job Shop Scheduling Optimization System Banner" width="100%" />

# Job Shop Scheduling Optimization System

**A Java Spring Boot web application comparing First-Come, First-Served (FCFS) scheduling against an Enhanced Genetic Algorithm using multi-objective scheduling metrics and interactive Chart.js visualizations.**

[![Live Demo](https://img.shields.io/badge/Live%20Demo-Render-00ffe0?style=for-the-badge&logo=render&logoColor=04050d)](https://jobscheduler-1.onrender.com)
[![GitHub Repository](https://img.shields.io/badge/GitHub-vishnuu45%2Fjobscheduler-b44dff?style=for-the-badge&logo=github&logoColor=white)](https://github.com/vishnuu45/jobscheduler)
[![Java CI with Maven](https://github.com/vishnuu45/jobscheduler/actions/workflows/ci.yml/badge.svg)](https://github.com/vishnuu45/jobscheduler/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

![Java 11](https://img.shields.io/badge/Java-11-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 2.7.18](https://img.shields.io/badge/Spring%20Boot-2.7.18-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.0-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)
![Chart.js](https://img.shields.io/badge/Chart.js-4.4.0-FF6384?style=flat-square&logo=chartdotjs&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?style=flat-square&logo=docker&logoColor=white)

</div>

---

## Table of Contents

- [Project Overview](#project-overview)
- [Live Demo](#live-demo)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Algorithm Explanation](#algorithm-explanation)
- [Performance Metrics](#performance-metrics)
- [Project Workflow](#project-workflow)
- [Project Screenshots](#project-screenshots)
- [Installation and Local Setup](#installation-and-local-setup)
- [Docker Setup](#docker-setup)
- [Render Deployment](#render-deployment)
- [Project Structure](#project-structure)
- [Documentation](#documentation)
- [Future Enhancements](#future-enhancements)
- [Contributing & Governance](#contributing--governance)
- [License](#license)
- [Author & Project Links](#author--project-links)

---

## Project Overview

The **Job Shop Scheduling Problem (JSSP)** is a classic combinatorial optimization problem in manufacturing and operations research: given $n$ jobs—each consisting of an ordered sequence of machine-specific operations with fixed processing times—find an execution order on $m$ machines that respects precedence and machine-capacity constraints while optimizing shop-floor performance.

Simple dispatching heuristics such as **First-Come, First-Served (FCFS)** schedule jobs purely in arrival order without considering machine bottlenecks, due dates, or workload balance. While fast, FCFS often leaves machines idle and produces high makespan and tardiness.

This project implements a full-stack **Spring Boot** optimization workbench that:
1. Executes both an **FCFS baseline scheduler** and an **Enhanced Genetic Algorithm (GA)** on either a built-in `12×6` manufacturing benchmark dataset (Tarigan et al., 2025) or any user-supplied JSSP dataset.
2. Evaluates schedules using multi-objective metrics (**Makespan**, **Penalty Points / Tardiness**, **Load Imbalance**, and **Computation Time**).
3. Visualizes results through interactive **Chart.js** graphs, **Gantt charts**, a **200-generation convergence curve**, and a **literature benchmark comparison** view.

---

## Live Demo

- **Production URL:** **[https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com)**
- **Health Check Endpoint:** `https://jobscheduler-1.onrender.com/health`

> **Note on Render Free Instance Cold Starts:** The live demo runs on Render's free tier, which spins down after periods of inactivity. If the service is sleeping, the first request may take ~30–60 seconds to wake up before responding normally.

---

## Key Features

- **Flexible Dataset Input (`/input`):** Accepts space- or comma-separated `(machine_id, processing_time)` operation pairs per job, or automatically loads the `12×6` benchmark dataset (Tarigan et al., 2025) when submitted blank, with line-level input validation (`DatasetLoader`, `GlobalExceptionHandler`).
- **FCFS Baseline Scheduling (`FCFSScheduler`):** Deterministic single-pass schedule respecting job operation order and machine availability.
- **Enhanced Genetic Algorithm (`EnhancedGA`):** Operation-based GA with Shortest Processing Time (SPT) smart initialization, JSSP-valid multiset Order Crossover (`jssp_OX`), adaptive mutation decay, stagnation restarts, and iterated swap local search.
- **Multi-Metric Performance Comparison (`/comparison`):** Side-by-side summary cards, percentage improvement badges, and a full metric table comparing FCFS vs. Enhanced GA.
- **Interactive Charts & Gantt Visualization:** Chart.js bar charts for Makespan and grouped metrics, stacked horizontal FCFS & GA Gantt charts, a 200-generation GA convergence curve, machine workload distribution, plus a dedicated operation-level Gantt view (`/gantt`).
- **Paper Comparison & Theory Views (`/paper-comparison`, `/theory`):** Compares Enhanced GA results against published Table 4 metrics from Tarigan et al. (2025) (*IEEE Access*) when running the `12×6` dataset, and explains the fitness formulation and GA operators.
- **Benchmark REST Comparison API (`/api/compare`):** Runs FCFS, `BasePaperGA`, and `EnhancedGA` on the `10×5` Lawrence `LA01` benchmark (`ComparisonService`) returning structured `ScheduleResult` and `ComparisonMetric` JSON data.

---

## Technology Stack

| Layer | Technology | Version | Role in Project |
| :--- | :--- | :--- | :--- |
| **Language** | Java (OpenJDK / Temurin) | `11` | Core backend and optimization algorithms (`pom.xml`) |
| **Framework** | Spring Boot (Web MVC) | `2.7.18` | Embedded Tomcat server, dependency injection, REST & MVC routing |
| **View Engine** | Thymeleaf | Boot `2.7.18` | Server-side HTML rendering and inline JS data binding |
| **Frontend UI** | HTML5, CSS3, Bootstrap, jQuery, Font Awesome | Bootstrap `5.3.3`, jQuery `3.7.1`, FA `6.5.1` | Responsive dark-themed dashboard and Gantt view (`pom.xml` WebJars & custom styles) |
| **Data Visualization** | Chart.js | `4.4.0` (CDN) / `3.9.1` (WebJar) | Bar charts, Gantt charts, convergence line chart, and machine workload charts |
| **Build Tool** | Apache Maven / Maven Wrapper | `3.9.12` | Dependency management, test execution, and fat JAR packaging |
| **Testing** | JUnit 5 & Spring MockMvc | Boot `2.7.18` | Unit tests for datasets/algorithms and MVC integration tests |
| **Containerization** | Docker | Multi-stage (`temurin-11`) | Reproducible build and runtime container image |
| **CI/CD & Hosting** | GitHub Actions & Render | — | Automated Maven build/test CI and live Docker deployment |

---

## System Architecture

```mermaid
flowchart LR
    User["User Browser"] -->|"GET / , /input"| Controller["HomeController"]
    User -->|"POST /run"| Controller
    Controller -->|"parseCustomInput() / loadDefaultDataset()"| Loader["DatasetLoader"]
    Loader -->|"List&lt;Job&gt;"| Controller
    Controller -->|"schedule(jobs)"| FCFS["FCFSScheduler"]
    Controller -->|"schedule(jobs)"| GA["EnhancedGA (Solver)"]
    FCFS -->|"Metrics + Gantt + Workload"| Controller
    GA -->|"Metrics + Gantt + Convergence + Workload"| Controller
    Controller -->|"HttpSession + Model"| Views["Thymeleaf Templates"]
    Views -->|"comparison / gantt / paper-comparison / theory"| User
    User -->|"GET /api/compare"| Controller
    Controller -->|"compareAllAlgorithms()"| Cmp["ComparisonService"]
    Cmp -->|"LA01 + BasePaperGA"| Loader
```

For package-level details and all HTTP endpoints, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Algorithm Explanation

### 1. FCFS Scheduling (`FCFSScheduler`)

Processes jobs strictly in input order ($J_1 \dots J_n$). Each operation $O_{j,o}$ on machine $m$ is scheduled at:

$$\text{start} = \max(\text{jobReady}[j],\; \text{machineReady}[m]), \qquad \text{end} = \text{start} + p_{j,o}$$

### 2. Enhanced Genetic Algorithm (`EnhancedGA`)

- **Chromosome Representation:** An operation-based permutation of length $\text{totalOps}$, where each job index `j` appears $|O_j|$ times. Scanning left-to-right schedules the next pending operation of job `j`, guaranteeing precedence feasibility.
- **Population Initialization:** `100` individuals total (`PAPER_POPULATION_SIZE = 100`). Up to `10%` (`10` individuals) are seeded via Shortest Processing Time (`makeSPTChromosome`) with bounded noise, and the rest are random valid multiset permutations.
- **Fitness Evaluation:** Minimizes the weighted multi-objective function:
  $$F = 1.0 \times \text{Makespan} + 0.5 \times \text{Penalty} + 0.3 \times \text{LoadImbalance}$$
- **Selection:** Tournament selection of size `3` (`TOURNAMENT_SIZE = 3`) plus elitism preserving the top `10` individuals (`PAPER_ELITE_SIZE = 10`).
- **Crossover:** JSSP-correct multiset Order Crossover (`jssp_OX`) applied at rate `0.8`, preserving a contiguous donor slice and filling remaining operation counts cyclically from the second parent.
- **Adaptive Mutation:** Swap mutation starting at `0.10` in generation `0` and decaying linearly toward `0.05` at generation `200` (`min(0.20, 0.05 + 0.05 * (1 - gen / 200))`).
- **Stagnation Restart & Local Search:** Reinitializes the population (preserving the best chromosome and `5` SPT seeds) if makespan stagnates for `40` generations; after `200` generations, applies `max(300, totalOps * 4)` iterated swap hill-climbing steps to refine the best schedule.

Full mathematical and implementation details are available in [docs/ALGORITHMS.md](docs/ALGORITHMS.md).

---

## Performance Metrics

All metrics below are computed directly from the scheduled operation start/end times in `FCFSScheduler.java` and `EnhancedGA.java`:

| Metric | Formula | Purpose |
| :--- | :--- | :--- |
| **Makespan (min)** | $\max_{j} C_j$ | Total time to complete all jobs; lower values indicate higher throughput. |
| **Penalty Points (min)** | $\sum_{j:\, d_j > 0} \max(0,\; C_j - d_j)$ | Total tardiness across jobs with due dates $d_j > 0$; measures deadline adherence. |
| **Load Imbalance (min)** | $\sum_{k=1}^{m} \|W_k - \bar{W}\|$ | Sum of absolute deviations of machine workloads $W_k$ from mean workload $\bar{W}$; lower values mean more balanced utilization. |
| **Computation Time (s)** | `(endMillis - startMillis) / 1000.0` | Wall-clock runtime required to compute the schedule. |

Extended metrics on `ScheduleResult` (used by `ComparisonService` / `/api/compare`) also compute **Mean Flow Time**, **Mean Tardiness**, **Max Tardiness**, **Tardy Jobs**, and **Machine Utilization (%)**. See [docs/PERFORMANCE_METRICS.md](docs/PERFORMANCE_METRICS.md).

---

## Project Workflow

1. **Start (`/`):** User opens the landing page and clicks **START TASK**.
2. **Dataset Input (`/input`):** User pastes a custom JSSP dataset (space/comma-separated) or leaves the field blank to load the `12×6` paper dataset.
3. **Validation & Execution (`POST /run`):** `DatasetLoader` validates and builds `List<Job>`. `FCFSScheduler` and `EnhancedGA` compute schedules, metrics, Gantt intervals, convergence history, and machine workloads, saving them to `HttpSession`.
4. **Comparison Dashboard (`/comparison`):** Displays the winner banner, 3 primary metric cards, full performance table, and 6 Chart.js graphs.
5. **Detailed Views (`/gantt`, `/paper-comparison`, `/theory`):** Users inspect operation-level Gantt bars and timestamps (`/gantt`), compare against Tarigan et al. (2025) Table 4 when using the paper dataset (`/paper-comparison`), or review algorithm theory (`/theory`).

---

## Project Screenshots

All screenshots below were captured from the live deployed application at [https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com).

### 1. Landing Page (`/`)
![Landing Page](assets/screenshots/01-home-page.png)

### 2. Dataset Input Page (`/input`)
![Dataset Input Page](assets/screenshots/02-input-page.png)

### 3. FCFS vs. Enhanced GA Comparison Dashboard (`/comparison`)
![Comparison Dashboard](assets/screenshots/03-comparison-dashboard.png)

### 4. Performance & Workload Graphs (`/comparison`)
![Performance Graphs](assets/screenshots/04-performance-graphs.png)

### 5. Paper Comparison — Tarigan et al. 2025 (`/paper-comparison`)
![Paper Comparison](assets/screenshots/05-paper-comparison.png)

### 6. Dedicated Gantt Chart & Schedule Table (`/gantt`)
![Gantt Chart](assets/screenshots/06-gantt-chart.png)

### 7. Theory & Analysis Page (`/theory`)
![Theory and Analysis](assets/screenshots/07-theory-analysis.png)

---

## Installation and Local Setup

### Prerequisites

- **Java Development Kit (JDK):** Java 11+ (project targets `11` in `pom.xml`)
- **Apache Maven:** `3.9+` (or use the included `./mvnw` / `mvnw.cmd` wrapper)
- **Git**

### Clone & Run Locally

```bash
git clone https://github.com/vishnuu45/jobscheduler.git
cd jobscheduler
```

**Run tests and build the executable JAR:**

```bash
./mvnw clean package
```

*(On Windows PowerShell / CMD, run `.\mvnw.cmd clean package`.)*

**Run the application:**

```bash
java -jar target/jobscheduler-1.0.0.jar
```

Or via Maven:

```bash
./mvnw spring-boot:run
```

By default (`server.port=${PORT:10000}` in `application.properties`), open:

- Application UI: `http://localhost:10000`
- Health Check: `http://localhost:10000/health`

To run on port `8080`, pass `-Dserver.port=8080` or set `PORT=8080`.

---

## Docker Setup

Build and run the multi-stage Docker container from the repository root:

```bash
docker build -t jobscheduler:1.0.0 .
docker run -p 10000:10000 -e PORT=10000 jobscheduler:1.0.0
```

Access the containerized app at `http://localhost:10000`.

---

## Render Deployment

The application is deployed on Render using Docker (`Dockerfile`):

- **Runtime:** Docker (`./Dockerfile`, repository root)
- **Port Binding:** `server.address=0.0.0.0` and `-Dserver.port=${PORT:-10000}`
- **Health Check Path:** `/health`
- **Live URL:** [https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com)

See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) for full deployment details.

---

## Project Structure

```text
jobscheduler/
├── .github/
│   └── workflows/
│       └── ci.yml                       # GitHub Actions CI (JDK 11, Maven compile, test, package)
├── .mvn/wrapper/
│   └── maven-wrapper.properties
├── assets/
│   ├── social-preview.png               # 1280x640 GitHub social preview banner
│   └── screenshots/                     # Live application screenshots + inventory
├── docs/
│   ├── ALGORITHMS.md                    # FCFS & Enhanced GA specification
│   ├── ARCHITECTURE.md                  # Spring Boot MVC architecture & routes
│   ├── DATASET_GUIDE.md                 # Input format, validation, and built-in datasets
│   ├── DEPLOYMENT.md                    # Docker & Render deployment guide
│   ├── GITHUB_PROFILE_README.md         # Standalone GitHub profile README template
│   ├── PERFORMANCE_METRICS.md           # Metric definitions and exact formulas
│   ├── RELEASE_NOTES_v1.0.0.md          # Prepared release notes for v1.0.0
│   └── USER_GUIDE.md                    # Step-by-step usage walkthrough
├── src/
│   ├── main/
│   │   ├── java/com/project/jobscheduler/
│   │   │   ├── JobschedulerApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── HomeController.java
│   │   │   ├── model/
│   │   │   │   ├── ComparisonMetric.java
│   │   │   │   ├── Job.java
│   │   │   │   ├── Operation.java
│   │   │   │   └── ScheduleResult.java
│   │   │   └── service/
│   │   │       ├── BasePaperGA.java
│   │   │       ├── ComparisonService.java
│   │   │       ├── DatasetLoader.java
│   │   │       ├── EnhancedGA.java
│   │   │       └── FCFSScheduler.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       │   ├── css/style.css
│   │       │   └── js/charts.js
│   │       └── templates/
│   │           ├── comparison.html
│   │           ├── gantt.html
│   │           ├── index.html
│   │           ├── input.html
│   │           ├── paper-comparison.html
│   │           └── theory.html
│   └── test/java/com/project/jobscheduler/
│       ├── HomeControllerIntegrationTests.java
│       └── JobSchedulerServiceTests.java
├── .dockerignore
├── .gitattributes
├── .gitignore
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── Dockerfile
├── LICENSE                              # MIT License
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── SECURITY.md
```

---

## Documentation

| Document | Description |
| :--- | :--- |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | System architecture, Mermaid diagram, classes, and HTTP endpoints |
| [docs/ALGORITHMS.md](docs/ALGORITHMS.md) | FCFS and Enhanced GA operators, hyperparameters, and thread safety |
| [docs/PERFORMANCE_METRICS.md](docs/PERFORMANCE_METRICS.md) | Exact formulas for primary and benchmark metrics |
| [docs/DATASET_GUIDE.md](docs/DATASET_GUIDE.md) | Dataset format, validation rules, `12×6` paper dataset, and `LA01` |
| [docs/USER_GUIDE.md](docs/USER_GUIDE.md) | Step-by-step UI walkthrough |
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | Docker and Render deployment instructions |
| [docs/RELEASE_NOTES_v1.0.0.md](docs/RELEASE_NOTES_v1.0.0.md) | Initial release notes for `v1.0.0` |
| [docs/GITHUB_PROFILE_README.md](docs/GITHUB_PROFILE_README.md) | Portfolio profile README draft |

---

## Future Enhancements

*The items below represent planned future improvements and are **not** currently implemented:*

- **Additional Scheduling Algorithms:** Add Simulated Annealing, Tabu Search, or Particle Swarm Optimization alongside FCFS and Enhanced GA.
- **Expanded Benchmark Suite:** Support selecting standard OR-Library JSSP benchmarks (`FT06`, `FT10`, `LA01`–`LA40`) directly from the `/input` UI.
- **Custom Due Dates & GA Tuning in UI:** Allow users to specify per-job due dates and adjust population size, generations, and fitness weights from the input form.
- **Experiment History Persistence:** Store past scheduling runs and comparisons in a relational database (e.g., PostgreSQL).
- **Exportable Reports:** Add CSV/JSON/PDF export for schedules, metrics, and Gantt data.
- **Asynchronous Execution:** Run large scheduling instances in background worker threads with progress updates for better multi-user scalability.

---

## Contributing & Governance

- **Contributing:** See [CONTRIBUTING.md](CONTRIBUTING.md)
- **Code of Conduct:** See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- **Security Policy:** See [SECURITY.md](SECURITY.md)
- **Changelog:** See [CHANGELOG.md](CHANGELOG.md)

---

## License

This project's original source code and documentation are licensed under the **MIT License** — see the [LICENSE](LICENSE) file for the full text.

Third-party frameworks, WebJars, and libraries referenced in `pom.xml` or templates (including Spring Boot, Bootstrap, Chart.js, jQuery, and Font Awesome) remain subject to their respective upstream licenses.

---

## Author & Project Links

- **Author:** Vishnu Vardhan
- **GitHub Profile:** [https://github.com/vishnuu45](https://github.com/vishnuu45)
- **Repository:** [https://github.com/vishnuu45/jobscheduler](https://github.com/vishnuu45/jobscheduler)
- **Live Demo:** [https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com)
