package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.Operation;
import com.project.jobscheduler.model.ScheduleResult;

@Service
public class EnhancedGA {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedGA.class);

    private static final int    PAPER_POPULATION_SIZE = 100;
    private static final int    PAPER_GENERATIONS     = 200;
    private static final double PAPER_CROSSOVER_RATE  = 0.8;
    private static final double PAPER_MUTATION_RATE   = 0.05;
    private static final int    PAPER_ELITE_SIZE      = 10;
    private static final int    TOURNAMENT_SIZE       = 3;

    private static final double ALPHA  = 1.0;
    private static final double BETA   = 0.5;
    private static final double LAMBDA = 0.3;

    private final boolean useAdaptiveMutation = true;
    private final boolean useLocalSearch      = true;
    private final boolean useSmartInit        = true;

    public ScheduleResult scheduleResult(List<Job> inputJobs) {
        return ScheduleResult.fromMap("Enhanced GA", schedule(inputJobs));
    }

    public Map<String, Object> schedule(List<Job> inputJobs) {
        if (inputJobs == null || inputJobs.isEmpty()) {
            throw new IllegalArgumentException("No jobs provided for Enhanced GA scheduling.");
        }
        return new Solver(inputJobs).run();
    }

    private final class Solver {
        private final List<Job> jobs;
        private final int numJobs;
        private final int numMachines;
        private final int totalOps;
        private final List<Double> convergenceData = new ArrayList<>();
        private final Random random = new Random();

        private Solver(List<Job> inputJobs) {
            this.jobs = inputJobs;
            this.numJobs = inputJobs.size();
            this.numMachines = getMaxMachineId() + 1;
            this.totalOps = inputJobs.stream()
                .mapToInt(j -> j.getOperations() == null ? 0 : j.getOperations().size())
                .sum();
        }

        private Map<String, Object> run() {
            if (totalOps <= 0 || numMachines <= 0) {
                throw new IllegalArgumentException("Jobs must contain at least one operation.");
            }

            logger.info("Starting Enhanced GA: {} jobs x {} machines ({} ops)", numJobs, numMachines, totalOps);
            logger.debug("Fitness: F = {}*Makespan + {}*Penalty + {}*LoadImbalance", ALPHA, BETA, LAMBDA);

            long startTime = System.currentTimeMillis();

            List<int[]> population = initializePopulation();
            logger.debug("Initial best makespan: {}", calculateMakespan(population.get(0)));

            int[] bestChromosome   = null;
            int   bestMakespanEver = Integer.MAX_VALUE;
            int   stagnationCnt    = 0;
            List<Double> finalGenMakespans = new ArrayList<>();

            for (int gen = 0; gen < PAPER_GENERATIONS; gen++) {

                double currentMR = PAPER_MUTATION_RATE;
                if (useAdaptiveMutation) {
                    currentMR = PAPER_MUTATION_RATE + PAPER_MUTATION_RATE * (1.0 - (double) gen / PAPER_GENERATIONS);
                    currentMR = Math.min(0.20, currentMR);
                }

                int[]    makespans = new int[population.size()];
                double[] penalties = new double[population.size()];
                double[] loadImbs  = new double[population.size()];
                double[] fitness   = new double[population.size()];

                for (int i = 0; i < population.size(); i++) {
                    int[]  sched  = population.get(i);
                    int[]  comp   = getCompletionTimes(sched);
                    makespans[i]  = getMaxCompletion(comp);
                    penalties[i]  = computePenalty(comp);
                    loadImbs[i]   = computeLoadImbalance(sched);
                    fitness[i]    = ALPHA * makespans[i] + BETA * penalties[i] + LAMBDA * loadImbs[i];
                }

                if (gen == PAPER_GENERATIONS - 1) {
                    finalGenMakespans.clear();
                    for (int m : makespans) {
                        finalGenMakespans.add((double) m);
                    }
                }

                int    genBestIdx = 0;
                double genBestFit = fitness[0];
                for (int i = 1; i < fitness.length; i++) {
                    if (fitness[i] < genBestFit) { genBestFit = fitness[i]; genBestIdx = i; }
                }

                convergenceData.add((double) makespans[genBestIdx]);

                if (makespans[genBestIdx] < bestMakespanEver) {
                    bestMakespanEver = makespans[genBestIdx];
                    bestChromosome   = population.get(genBestIdx).clone();
                    stagnationCnt    = 0;
                    if (gen % 20 == 0 || gen < 3) {
                        logger.debug("Gen {}: makespan={} penalty={} loadImb={}",
                            gen, bestMakespanEver,
                            String.format("%.0f", penalties[genBestIdx]),
                            String.format("%.1f", loadImbs[genBestIdx]));
                    }
                } else {
                    stagnationCnt++;
                }

                if (stagnationCnt >= 40) {
                    logger.debug("Stagnation restart at gen {}", gen);
                    population = restartPopulation(bestChromosome);
                    stagnationCnt = 0;
                    continue;
                }

                Integer[] indices = new Integer[population.size()];
                for (int i = 0; i < indices.length; i++) indices[i] = i;
                final double[] fitFinal = fitness;
                Arrays.sort(indices, Comparator.comparingDouble(i -> fitFinal[i]));

                List<int[]> next = new ArrayList<>();
                for (int e = 0; e < PAPER_ELITE_SIZE && e < indices.length; e++)
                    next.add(population.get(indices[e]).clone());

                while (next.size() < PAPER_POPULATION_SIZE) {
                    int[] p1 = tournamentSelect(population, fitness);
                    int[] p2 = tournamentSelect(population, fitness);
                    int[] child1, child2;
                    if (random.nextDouble() < PAPER_CROSSOVER_RATE) {
                        int[][] ch = jssp_OX(p1, p2);
                        child1 = ch[0]; child2 = ch[1];
                    } else {
                        child1 = p1.clone(); child2 = p2.clone();
                    }
                    child1 = mutate(child1, currentMR);
                    child2 = mutate(child2, currentMR);
                    next.add(child1);
                    if (next.size() < PAPER_POPULATION_SIZE) next.add(child2);
                }
                population = next;
            }

            if (useLocalSearch && bestChromosome != null) {
                int before = calculateMakespan(bestChromosome);
                bestChromosome = localSearch(bestChromosome);
                logger.debug("Local search: {} -> {}", before, calculateMakespan(bestChromosome));
            }

            if (bestChromosome == null) bestChromosome = population.get(0);

            double computationTime = (System.currentTimeMillis() - startTime) / 1000.0;
            logger.info("Enhanced GA completed in {}s", String.format("%.2f", computationTime));

            return decodeSolution(bestChromosome, computationTime, finalGenMakespans);
        }

        private int[] makeRandomChromosome() {
            List<Integer> pool = new ArrayList<>(totalOps);
            for (int j = 0; j < numJobs; j++) {
                int ops = jobs.get(j).getOperations().size();
                for (int k = 0; k < ops; k++) pool.add(j);
            }
            Collections.shuffle(pool, random);
            int[] ch = new int[totalOps];
            for (int i = 0; i < totalOps; i++) ch[i] = pool.get(i);
            return ch;
        }

        private int[] makeSPTChromosome() {
            int[] totalPT = new int[numJobs];
            for (int j = 0; j < numJobs; j++)
                for (Operation op : jobs.get(j).getOperations()) totalPT[j] += op.getProcessingTime();

            List<Integer> pool = new ArrayList<>(totalOps);
            for (int j = 0; j < numJobs; j++) {
                int ops = jobs.get(j).getOperations().size();
                for (int k = 0; k < ops; k++) pool.add(j);
            }

            // Pre-compute noise to keep comparator consistent (avoids contract violation)
            int[] noise = new int[numJobs];
            for (int j = 0; j < numJobs; j++) noise[j] = random.nextInt(20);

            pool.sort(Comparator.comparingInt(j -> totalPT[j] + noise[j]));

            int[] ch = new int[totalOps];
            for (int i = 0; i < totalOps; i++) ch[i] = pool.get(i);
            return ch;
        }

        private List<int[]> initializePopulation() {
            List<int[]> pop = new ArrayList<>();
            if (useSmartInit) {
                int seeds = Math.min(10, PAPER_POPULATION_SIZE / 5);
                for (int i = 0; i < seeds; i++) pop.add(makeSPTChromosome());
            }
            while (pop.size() < PAPER_POPULATION_SIZE) pop.add(makeRandomChromosome());
            return pop;
        }

        private List<int[]> restartPopulation(int[] elite) {
            List<int[]> pop = new ArrayList<>();
            pop.add(elite.clone());
            if (useSmartInit) {
                int seeds = Math.min(5, PAPER_POPULATION_SIZE / 10);
                for (int i = 0; i < seeds; i++) pop.add(makeSPTChromosome());
            }
            while (pop.size() < PAPER_POPULATION_SIZE) pop.add(makeRandomChromosome());
            return pop;
        }

        private int[] getCompletionTimes(int[] chromosome) {
            int[] jobProgress  = new int[numJobs];
            int[] machineReady = new int[numMachines];
            int[] jobReady     = new int[numJobs];
            int[] completion   = new int[numJobs];
            for (int jobId : chromosome) {
                if (jobId < 0 || jobId >= numJobs) continue;
                int opIdx = jobProgress[jobId];
                List<Operation> ops = jobs.get(jobId).getOperations();
                if (opIdx >= ops.size()) continue;
                Operation op = ops.get(opIdx);
                int mach = op.getMachineId();
                if (mach < 0 || mach >= numMachines) continue;
                int start = Math.max(jobReady[jobId], machineReady[mach]);
                int end   = start + op.getProcessingTime();
                machineReady[mach] = end;
                jobReady[jobId]    = end;
                jobProgress[jobId]++;
                if (opIdx == ops.size() - 1) completion[jobId] = end;
            }
            return completion;
        }

        private int[] getMachineWorkloads(int[] chromosome) {
            int[] workload    = new int[numMachines];
            int[] jobProgress = new int[numJobs];
            for (int jobId : chromosome) {
                if (jobId < 0 || jobId >= numJobs) continue;
                int opIdx = jobProgress[jobId];
                List<Operation> ops = jobs.get(jobId).getOperations();
                if (opIdx >= ops.size()) continue;
                Operation op = ops.get(opIdx);
                int mach = op.getMachineId();
                if (mach >= 0 && mach < numMachines) workload[mach] += op.getProcessingTime();
                jobProgress[jobId]++;
            }
            return workload;
        }

        private int calculateMakespan(int[] chromosome) {
            return getMaxCompletion(getCompletionTimes(chromosome));
        }

        private int getMaxCompletion(int[] comp) {
            int max = 0;
            for (int t : comp) if (t > max) max = t;
            return max;
        }

        // Paper formula: Penalty = tardiness ONLY = sum(max(0, Cj - dj))
        private double computePenalty(int[] completionTimes) {
            double penalty = 0;
            for (int i = 0; i < numJobs; i++) {
                int due = jobs.get(i).getDueDate();
                if (due > 0) {
                    penalty += Math.max(0, completionTimes[i] - due);
                }
            }
            return penalty;
        }

        // Paper formula: Load Imbalance = sum|Wm - avg|
        private double computeLoadImbalance(int[] chromosome) {
            int[] workload = getMachineWorkloads(chromosome);
            double avg = 0;
            for (int w : workload) avg += w;
            avg /= numMachines;
            double imbalance = 0;
            for (int w : workload) imbalance += Math.abs(w - avg);
            return imbalance;
        }

        private int[][] jssp_OX(int[] p1, int[] p2) {
            int len = p1.length;
            int cx1 = random.nextInt(len);
            int cx2 = random.nextInt(len);
            if (cx1 > cx2) { int t = cx1; cx1 = cx2; cx2 = t; }
            return new int[][]{ buildOxChild(p1, p2, cx1, cx2), buildOxChild(p2, p1, cx1, cx2) };
        }

        private int[] buildOxChild(int[] donor, int[] filler, int cx1, int cx2) {
            int len = donor.length;
            int[] child = new int[len];
            Arrays.fill(child, -1);
            int[] remaining = new int[numJobs];
            for (int j = 0; j < numJobs; j++) remaining[j] = jobs.get(j).getOperations().size();
            for (int i = cx1; i <= cx2; i++) { child[i] = donor[i]; remaining[donor[i]]--; }
            int writePos = (cx2 + 1) % len;
            int readPos  = (cx2 + 1) % len;
            int filled = 0, empty = len - (cx2 - cx1 + 1);
            while (filled < empty) {
                int gene = filler[readPos];
                if (remaining[gene] > 0) {
                    while (child[writePos] != -1) writePos = (writePos + 1) % len;
                    child[writePos] = gene; remaining[gene]--; filled++;
                }
                readPos = (readPos + 1) % len;
            }
            for (int i = 0; i < len; i++) {
                if (child[i] == -1) {
                    for (int j = 0; j < numJobs; j++) {
                        if (remaining[j] > 0) { child[i] = j; remaining[j]--; break; }
                    }
                }
            }
            return child;
        }

        private int[] mutate(int[] chromosome, double rate) {
            int[] ch = chromosome.clone();
            int swaps = 1 + (int)(ch.length * rate);
            for (int s = 0; s < swaps; s++) {
                if (random.nextDouble() < rate) {
                    int i = random.nextInt(ch.length);
                    int j = random.nextInt(ch.length);
                    int tmp = ch[i]; ch[i] = ch[j]; ch[j] = tmp;
                }
            }
            return ch;
        }

        private int[] localSearch(int[] chromosome) {
            int[] best     = chromosome.clone();
            int   bestMake = calculateMakespan(best);
            int   iters    = Math.max(300, totalOps * 4);
            for (int iter = 0; iter < iters; iter++) {
                int[] nb  = best.clone();
                int   i   = random.nextInt(nb.length);
                int   j   = random.nextInt(nb.length);
                int   tmp = nb[i]; nb[i] = nb[j]; nb[j] = tmp;
                int nbMake = calculateMakespan(nb);
                if (nbMake < bestMake) { best = nb; bestMake = nbMake; }
            }
            return best;
        }

        private int[] tournamentSelect(List<int[]> pop, double[] fitness) {
            int best = random.nextInt(pop.size());
            for (int i = 1; i < TOURNAMENT_SIZE; i++) {
                int cand = random.nextInt(pop.size());
                if (fitness[cand] < fitness[best]) best = cand;
            }
            return pop.get(best).clone();
        }

        private Map<String, Object> decodeSolution(int[] chromosome, double computationTime, List<Double> finalGenMakespans) {
            Map<String, Object> result = new HashMap<>();

            int[] jobProgress     = new int[numJobs];
            int[] machineReady    = new int[numMachines];
            int[] jobReady        = new int[numJobs];
            int[] jobCompletion   = new int[numJobs];
            int[] machineWorkload = new int[numMachines];
            List<Map<String, Object>> gantt = new ArrayList<>();

            for (int jobId : chromosome) {
                if (jobId < 0 || jobId >= numJobs) continue;
                int opIdx = jobProgress[jobId];
                List<Operation> ops = jobs.get(jobId).getOperations();
                if (opIdx >= ops.size()) continue;
                Operation op = ops.get(opIdx);
                int mach = op.getMachineId();
                if (mach < 0 || mach >= numMachines) continue;
                int start = Math.max(jobReady[jobId], machineReady[mach]);
                int end   = start + op.getProcessingTime();
                machineReady[mach]     = end;
                jobReady[jobId]        = end;
                machineWorkload[mach] += op.getProcessingTime();
                jobProgress[jobId]++;
                if (opIdx == ops.size() - 1) jobCompletion[jobId] = end;
                Map<String, Object> g = new HashMap<>();
                g.put("job",     "Job " + (jobId + 1));
                g.put("machine", "M" + (mach + 1));
                g.put("start",   start);
                g.put("end",     end);
                gantt.add(g);
            }

            // Metric 1: Makespan
            int makespan = 0;
            double totalFlowTime = 0.0;
            for (int i = 0; i < numJobs; i++) {
                int t = jobReady[i];
                if (t > makespan) makespan = t;
                totalFlowTime += (jobCompletion[i] - jobs.get(i).getReleaseTime());
            }
            double meanFlowTime = totalFlowTime / numJobs;

            // Metric 2: Penalty = tardiness ONLY = sum(max(0, Cj - dj))
            double penalty = 0;
            double maxTardiness = 0;
            int tardyJobs = 0;
            for (int i = 0; i < numJobs; i++) {
                int due = jobs.get(i).getDueDate();
                if (due > 0) {
                    double tardiness = Math.max(0, jobCompletion[i] - due);
                    penalty += tardiness;
                    if (tardiness > maxTardiness) maxTardiness = tardiness;
                    if (tardiness > 0) tardyJobs++;
                }
            }
            double meanTardiness = penalty / numJobs;

            // Metric 3: Load Imbalance = sum|Wm - avg|
            double totalProcTime = 0;
            for (int w : machineWorkload) totalProcTime += w;
            double avgW = totalProcTime / numMachines;
            double loadImbalance = 0;
            for (int w : machineWorkload) loadImbalance += Math.abs(w - avgW);
            double utilization = makespan > 0 ? (totalProcTime / (numMachines * (double) makespan)) * 100.0 : 0.0;

            // Machine workload for chart
            List<Map<String, Object>> workloadData = new ArrayList<>();
            for (int m = 0; m < numMachines; m++) {
                Map<String, Object> wd = new HashMap<>();
                wd.put("machine",  "M" + (m + 1));
                wd.put("workload", machineWorkload[m]);
                workloadData.add(wd);
            }

            Map<String, List<Double>> boxPlotData = new HashMap<>();
            boxPlotData.put("finalGeneration", finalGenMakespans);
            boxPlotData.put("convergence", new ArrayList<>(convergenceData));

            logger.info("Enhanced GA Results -> Makespan: {}, Penalty: {}, Load Imbalance: {}, Time: {}s",
                makespan, String.format("%.0f", penalty), String.format("%.1f", loadImbalance),
                String.format("%.2f", computationTime));

            result.put("algorithm",           "Enhanced GA");
            result.put("makespan",            (double) makespan);
            result.put("penalty",             penalty);
            result.put("loadImbalance",       loadImbalance);
            result.put("meanFlowTime",        meanFlowTime);
            result.put("meanTardiness",       meanTardiness);
            result.put("maxTardiness",        maxTardiness);
            result.put("tardyJobs",           (double) tardyJobs);
            result.put("utilization",         utilization);
            result.put("computationTime",     computationTime);
            result.put("ganttData",           gantt);
            result.put("convergenceData",     convergenceData);
            result.put("machineWorkloadData", workloadData);
            result.put("boxPlotData",         boxPlotData);
            return result;
        }

        private int getMaxMachineId() {
            int max = 0;
            for (Job job : jobs) {
                if (job.getOperations() == null) continue;
                for (Operation op : job.getOperations()) {
                    if (op.getMachineId() > max) max = op.getMachineId();
                }
            }
            return max;
        }
    }
}