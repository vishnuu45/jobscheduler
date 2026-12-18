# Performance Metrics

Every metric documented below is directly computed in `FCFSScheduler.java`, `EnhancedGA.java`, `HomeController.java`, and `ComparisonService.java`.

## Primary Paper Metrics (UI & Dashboard)

These four metrics are displayed in the `/comparison` performance table and `/theory` analysis page (`HomeController.buildMetrics`), with the first three highlighted in the top summary cards:

### 1. Makespan (min)
- **Meaning:** Total elapsed time from the start of the first operation (`0`) until the last job completes.
- **Formula:**
  $$\text{Makespan} = \max_{j \in \{1..n\}} C_j$$
  where $C_j$ is the completion time of the final operation of job $j$.
- **Why it matters:** Directly measures total production cycle time and shop-floor throughput.
- **Comparison:** Lower is better. Improvement percentage in `HomeController`:
  $$\text{Improvement (\%)} = \frac{\text{FCFS} - \text{GA}}{\text{FCFS}} \times 100$$

### 2. Penalty Points (min)
- **Meaning:** Total tardiness across all jobs that have a configured due date ($d_j > 0$).
- **Formula:**
  $$\text{Penalty} = \sum_{\substack{j=1 \\ d_j > 0}}^{n} \max(0,\; C_j - d_j)$$
- **Why it matters:** Quantifies missed delivery deadlines. Note that custom user inputs without explicit due dates default to `dueDate = 0`, yielding `penalty = 0`, whereas the built-in `12x6` paper dataset (`PAPER_DUE_DATES`) and `LA01` benchmark (`1.5 * totalProcessingTime`) set per-job due dates.
- **Comparison:** Lower is better.

### 3. Load Imbalance (min)
- **Meaning:** Total absolute deviation of machine workloads from the mean workload across all $m$ machines.
- **Formula:**
  $$\bar{W} = \frac{1}{m} \sum_{k=1}^{m} W_k, \qquad \text{LoadImbalance} = \sum_{k=1}^{m} |W_k - \bar{W}|$$
  where $W_k$ is the sum of processing times assigned to machine $k$.
- **Why it matters:** Measures how evenly work is distributed across machines, preventing localized bottlenecks or idle machinery.
- **Comparison:** Lower is better.

### 4. Computation Time (s)
- **Meaning:** Wall-clock execution time in seconds (`(System.currentTimeMillis() - startTime) / 1000.0`).
- **Why it matters:** Shows the runtime trade-off between single-pass FCFS dispatch and 20,000+ GA schedule evaluations plus local search.

---

## Extended Benchmark Metrics (`ScheduleResult` & `ComparisonService`)

Used by `ComparisonService` (`/api/compare`) and populated on `ScheduleResult` by both `FCFSScheduler` and `EnhancedGA`:

| Metric | Formula | Interpretation |
| :--- | :--- | :--- |
| **Mean Flow Time** | $\frac{1}{n} \sum_{j=1}^{n} (C_j - r_j)$ (where release time $r_j = 0$ by default) | Average time a job spends in the system; lower is better. |
| **Mean Tardiness** | $\frac{\text{Penalty}}{n}$ | Average lateness per job; lower is better. |
| **Max Tardiness** | $\max_{j:\, d_j > 0} \max(0, C_j - d_j)$ | Worst-case deadline overrun; lower is better. |
| **Tardy Jobs** | $\left|\{j : d_j > 0 \land C_j > d_j\}\right|$ | Count of jobs completing after their due date; lower is better. |
| **Utilization (%)** | $\frac{\sum_{k=1}^{m} W_k}{m \times \text{Makespan}} \times 100$ | Percentage of total machine capacity spent productively processing operations; higher is better. |

In `ComparisonMetric`, improvement vs. the paper baseline is computed as:
- **Minimize metrics:** $\frac{\text{Paper} - \text{EnhancedGA}}{\text{Paper}} \times 100$
- **Utilization (higher is better):** $\frac{\text{EnhancedGA} - \text{Paper}}{\text{Paper}} \times 100$
