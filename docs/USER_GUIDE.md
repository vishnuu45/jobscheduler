# User Guide

Follow this walkthrough to run Job Shop Scheduling comparisons in the web application.

## Step 1: Landing Page (`/`)

Open the live application at [https://jobscheduler-1.onrender.com](https://jobscheduler-1.onrender.com) (or `http://localhost:10000` locally) and click **START TASK**.

## Step 2: Enter or Auto-Load Dataset (`/input`)

You have two options on the Dataset Input page:
1. **Default Paper Dataset (12×6):** Leave the text box completely blank and click **▶ RUN SCHEDULER**. The application automatically loads the 12-job × 6-machine dataset from Tarigan et al. (2025).
2. **Custom Dataset:** Paste one job per line as pairs of `machine_id processing_time` (space- or comma-separated), then click **▶ RUN SCHEDULER**.
   - Example:
     ```text
     0 45 1 30 2 60
     1 75 2 55 0 60
     ```

If an invalid line is entered, an error banner explains the line number and expected format.

## Step 3: Explore Comparison Results (`/comparison`)

The results dashboard presents:
- **Winner Banner:** Highlights whether Enhanced GA improved Makespan over FCFS and shows the percentage reduction.
- **Top Metric Cards:** Side-by-side FCFS vs. Enhanced GA values for Makespan, Penalty Points, and Load Imbalance.
- **Full Performance Table:** Includes Computation Time alongside the three primary metrics.
- **Interactive Charts (Chart.js):**
  - Makespan Comparison Bar Chart
  - Grouped All-3-Metrics Comparison
  - FCFS Gantt Chart (`Fig 2`)
  - Enhanced GA Gantt Chart (`Fig 3`)
  - GA Convergence Curve across 200 generations (`Fig 4`)
  - Machine Workload Distribution (`Fig 5`)

## Step 4: Dedicated Gantt View (`/gantt`)

Visit `/gantt` (for Enhanced GA) or `/gantt?algo=fcfs` (for FCFS) to view the full operation-by-operation schedule table (`Job`, `Machine`, `Start Time`, `End Time`, `Duration`) and horizontal timeline bars.

## Step 5: Paper Comparison (`/paper-comparison`) or Theory (`/theory`)

- When running the **default 12×6 paper dataset**, click **Paper Comparison →** to compare Enhanced GA against Table 4 of Tarigan et al. (2025) (*Baseline Static FCFS*, *Dynamic GA*, and *Proposed GASS*).
- When running a **custom dataset**, click **Why GA is Better →** (`/theory`) to inspect the fitness function, algorithmic enhancements, and computed dataset results.
