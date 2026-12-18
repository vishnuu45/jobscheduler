# Scheduling Algorithms

This document details the exact scheduling algorithms implemented in `FCFSScheduler.java` and `EnhancedGA.java`.

## 1. Problem Formulation (Job Shop Scheduling Problem)

Each dataset consists of $n$ jobs $\{J_1, \dots, J_n\}$ and $m$ machines $\{M_1, \dots, M_m\}$.
- Each job $J_j$ has an ordered sequence of operations $O_{j,1}, O_{j,2}, \dots, O_{j,k_j}$.
- Each operation requires a specific machine ID (`0`-indexed internally, displayed as `M1`..`Mm`) and a positive integer processing time $p_{j,o}$.
- **Precedence constraint:** Operation $O_{j,o}$ cannot start until $O_{j,o-1}$ has finished (`jobReady[j]`).
- **Machine capacity constraint:** Each machine processes at most one operation at a time (`machineReady[m]`).
- Thus, the start time of an operation is:

$$\text{start} = \max(\text{jobReady}[j], \text{machineReady}[m]), \quad \text{end} = \text{start} + p_{j,o}$$

---

## 2. FCFS Baseline (`FCFSScheduler.java`)

`FCFSScheduler` processes jobs sequentially in input arrival order ($J_1, J_2, \dots, J_n$), scheduling every operation of job $J_j$ as early as `Math.max(jobReady, machineReady[mach])` before moving to job $J_{j+1}$.

- **Time Complexity:** $O(\text{totalOps})$ single-pass deterministic schedule.
- **Characteristics:** Zero search or optimization; serves as the unoptimized baseline for evaluating the Genetic Algorithm.

---

## 3. Enhanced Genetic Algorithm (`EnhancedGA.java`)

`EnhancedGA` uses an operation-based permutation representation and evolves schedules over fixed paper-aligned hyperparameters, augmented with four enhancements.

### Hyperparameters

| Parameter | Constant | Value |
| :--- | :--- | :--- |
| Population Size | `PAPER_POPULATION_SIZE` | `100` |
| Generations | `PAPER_GENERATIONS` | `200` |
| Crossover Rate | `PAPER_CROSSOVER_RATE` | `0.8` |
| Base Mutation Rate | `PAPER_MUTATION_RATE` | `0.05` |
| Elite Size | `PAPER_ELITE_SIZE` | `10` |
| Tournament Size | `TOURNAMENT_SIZE` | `3` |
| Fitness Weights | `ALPHA`, `BETA`, `LAMBDA` | `1.0`, `0.5`, `0.3` |

### Chromosome Representation

- Operation-based encoding of length $\text{totalOps} = \sum_{j=1}^{n} |O_j|$.
- Each gene is a job index `0 .. numJobs - 1`, appearing exactly $|O_j|$ times in the chromosome.
- Decoding scans the chromosome left-to-right; the $k$-th occurrence of job `j` schedules the $k$-th operation of job `j` at `Math.max(jobReady[j], machineReady[mach])`. This encoding guarantees precedence feasibility for every permutation.

### Multi-Objective Fitness Function

For every chromosome in the population, `EnhancedGA` minimizes:

$$F = \alpha \cdot \text{Makespan} + \beta \cdot \text{Penalty} + \lambda \cdot \text{LoadImbalance}$$

with $\alpha = 1.0$, $\beta = 0.5$, $\lambda = 0.3$.

### Genetic Operators & Four Enhancements

1. **SPT Smart Initialization (`useSmartInit = true`):**
   - Up to `min(10, PAPER_POPULATION_SIZE / 5)` (`10`) individuals are seeded using Shortest Processing Time (`makeSPTChromosome`) based on each job's total processing time plus small deterministic-per-run random noise `[0, 20)`.
   - The remaining `90` individuals are random valid multiset permutations (`makeRandomChromosome`).
2. **Tournament Selection (`tournamentSelect`):**
   - Picks `3` candidates uniformly at random and returns a clone of the lowest-fitness individual.
3. **JSSP Multiset Order Crossover (`jssp_OX` / `buildOxChild`):**
   - Applied with probability `0.8`.
   - Copies a contiguous slice `[cx1, cx2]` from `donor`, tracks remaining job operation counts, and fills remaining positions cyclically from `filler` without exceeding any job's operation count.
4. **Adaptive Swap Mutation (`useAdaptiveMutation = true`):**
   - Mutation rate decays linearly across generations from `0.10` at generation `0` down to `0.05` at generation `200` (clamped at `0.20`):
     $$\text{currentMR} = \min\left(0.20,\; 0.05 + 0.05 \cdot \left(1 - \frac{\text{gen}}{200}\right)\right)$$
   - Performs up to `1 + (int)(length * currentMR)` random index swaps, each applied with probability `currentMR`.
5. **Elitism:**
   - Top `10` chromosomes sorted by lowest fitness are preserved directly into the next generation.
6. **Stagnation Restart (`stagnationCnt >= 40`):**
   - If the best makespan does not improve for `40` consecutive generations, the population is reinitialized keeping the `bestChromosome` elite, up to `5` SPT seeds, and fresh random chromosomes.
7. **Iterated Swap Local Search (`useLocalSearch = true`):**
   - After `200` generations complete, runs `max(300, totalOps * 4)` random two-position swap hill-climbing steps on `bestChromosome`, accepting any neighbor that strictly reduces makespan.

### Thread Safety

Each call to `EnhancedGA.schedule(List<Job>)` instantiates a dedicated private `Solver` object holding the run's `jobs`, `convergenceData`, and `Random` instance, ensuring concurrent HTTP requests do not interfere with each other.
