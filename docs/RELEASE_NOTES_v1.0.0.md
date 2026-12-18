# Release Notes — v1.0.0

**Release Tag:** `v1.0.0`  
**Release Title:** `Job Shop Scheduling Optimization System – Initial Release`  
**Target Branch:** `main`  
**Live Deployment:** [https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com)

---

## Overview

Initial tracked release of the **Job Shop Scheduling Optimization System**, a Java 11 and Spring Boot 2.7.18 web application for comparing First-Come, First-Served (FCFS) dispatching against an Enhanced Genetic Algorithm (GA) across standard and custom Job Shop Scheduling Problem (JSSP) datasets.

## Implemented Features & Algorithms

- **FCFS Baseline Scheduler (`FCFSScheduler`):** Deterministic single-pass job dispatch following input arrival order while enforcing machine capacity and operation precedence constraints.
- **Enhanced Genetic Algorithm (`EnhancedGA`):**
  - Operation-based multiset permutation representation (`population = 100`, `generations = 200`, `elite = 10`, `tournament = 3`, `crossoverRate = 0.8`).
  - Multi-objective fitness: `F = 1.0 * Makespan + 0.5 * Penalty + 0.3 * LoadImbalance`.
  - Four enhancements: SPT smart initialization (10% seeds), JSSP-valid multiset Order Crossover (`jssp_OX`), adaptive mutation (`0.10 -> 0.05`), stagnation restart (after 40 non-improving generations), and iterated swap local search.
  - Thread-safe per-request `Solver` execution.
- **Datasets & Reference Comparison (`DatasetLoader`, `ComparisonService`, `BasePaperGA`):**
  - Built-in `12x6` dataset (Tarigan et al., 2025) with due dates (`PAPER_DUE_DATES`).
  - Built-in `10x5` Lawrence `LA01` benchmark (`loadLA01Dataset()`) exposed via `/api/compare`.
  - Custom space- or comma-delimited job input with line-level validation (`GlobalExceptionHandler`).
- **Interactive Visualizations:**
  - Chart.js (`4.4.0`) comparison bar charts, FCFS & GA Gantt charts, convergence curve, and machine workload chart on `/comparison`.
  - Dedicated timeline bar view and full operation table on `/gantt`.
  - Literature comparison view on `/paper-comparison` and mathematical breakdown on `/theory`.

## Technology Stack

- **Backend:** Java 11, Spring Boot 2.7.18, Spring Web MVC, Thymeleaf
- **Frontend:** HTML5, CSS3, JavaScript, Chart.js 4.4.0, Bootstrap 5.3.3, jQuery 3.7.1, Font Awesome 6.5.1
- **Build & DevOps:** Apache Maven 3.9, Multi-stage Docker (`maven:3.9-eclipse-temurin-11` -> `eclipse-temurin:11-jre`), GitHub Actions CI, Render

## Known Limitations

- Scheduling state is stored per browser session (`HttpSession`) rather than a persistent database.
- Custom datasets pasted without due dates evaluate tardiness `Penalty` as `0`.
- Render free-tier hosting may incur a cold-start delay (30–60s) after periods of inactivity.
- Stochastic GA runs may yield slightly different schedules across invocations on the same dataset.

## Manual GitHub Release Instructions

1. Open [https://github.com/vishnuu45/jobscheduler/releases/new](https://github.com/vishnuu45/jobscheduler/releases/new).
2. Set **Tag version** to `v1.0.0` (target: `main`).
3. Set **Release title** to `Job Shop Scheduling Optimization System – Initial Release`.
4. Copy the sections above into the release description and click **Publish release**.
