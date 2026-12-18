# Dataset Guide

This guide explains how `DatasetLoader.java` parses, validates, and classifies datasets.

## Input Format

Each non-empty line in the dataset represents **one job**, written as pairs of `(machine_id, processing_time)` separated by **spaces or commas**:

```text
machine_id  processing_time  machine_id  processing_time  ...
```

### Rules & Validation (`DatasetLoader.parseLines`)

- Empty or whitespace-only custom input triggers **auto-loading of the default 12×6 paper dataset**.
- Each non-empty line must contain an **even number** of tokens (at least 2 tokens = 1 operation).
- `machine_id` must be a non-negative integer (`>= 0`, `0`-indexed; displayed in charts as `M1`, `M2`, ...).
- `processing_time` must be a positive integer (`> 0`).
- Invalid formats (odd token count, non-numeric tokens, negative machine IDs, or non-positive processing times) throw an `IllegalArgumentException` with the offending line number and are displayed gracefully on `/input`.

### Example Custom 3×3 Dataset

```text
0 20 1 30 2 15
1 25 0 15 2 20
2 10 1 20 0 30
```

Comma-separated lines are equally valid:

```text
0,20,1,30,2,15
1,25,0,15,2,20
2,10,1,20,0,30
```

---

## Built-in Datasets

### 1. Default 12×6 Paper Dataset (`loadDefaultDataset()`)

When the input form is submitted blank (or when the pasted input matches `PAPER_SIGNATURE` after normalization), the system loads the 12-job × 6-machine dataset from **Tarigan et al. (2025)** (*IEEE Access*, DOI: `10.1109/ACCESS.2025.3630184`), along with the 12 job due dates:

```text
PAPER_DUE_DATES = {300, 350, 400, 420, 380, 360, 410, 390, 430, 370, 395, 415}
```

When `isPaperDataset(...)` returns `true`, the UI enables the **Paper Comparison** route (`/paper-comparison`) comparing the live Enhanced GA run against the paper's published Table 4 values:

| Scenario | Makespan (min) | Penalty (min) | Load Imbalance (min) |
| :--- | :---: | :---: | :---: |
| Baseline Static (FCFS) | 1,250 | 4,500 | 320 |
| Dynamic GA | 1,180 | 3,200 | 210 |
| Proposed GASS (Paper) | 1,105 | 2,150 | 145 |

### 2. Lawrence LA01 10×5 Benchmark (`loadLA01Dataset()`)

Used by `ComparisonService` (`/api/compare`), loading the classic 10-job × 5-machine OR-Library **LA01** benchmark with Total Work Content (TWK) due dates (`1.5 × totalProcessingTime`).
