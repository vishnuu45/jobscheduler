package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.Operation;

@Service
public class DatasetLoader {

    // Paper's exact dataset as normalized string for detection
    private static final String PAPER_SIGNATURE =
        "0,45,1,30,2,60,3,25,4,40,5,35|" +
        "1,75,2,55,3,40,0,60,4,30,5,45|" +
        "2,85,3,50,4,70,1,45,0,55,5,65|" +
        "3,95,4,40,5,80,0,35,1,50,2,45|" +
        "4,65,5,55,0,45,1,70,2,60,3,50|" +
        "5,75,0,60,1,55,2,80,3,45,4,70|" +
        "0,55,1,65,2,75,3,85,4,45,5,60|" +
        "1,80,2,70,3,60,4,50,5,90,0,40|" +
        "2,90,3,55,4,65,5,75,0,45,1,70|" +
        "3,70,4,85,5,60,0,50,1,80,2,55|" +
        "4,60,5,75,0,85,1,55,2,70,3,65|" +
        "5,50,0,70,1,60,2,85,3,55,4,75";

    private static final int[] PAPER_DUE_DATES = {
        300, 350, 400, 420, 380, 360, 410, 390, 430, 370, 395, 415
    };

    // Standard OR-Library Lawrence LA01 (10 jobs x 5 machines) benchmark
    private static final String LA01_DATA =
        "1 21 0 53 4 95 3 55 2 34\n" +
        "0 21 3 52 4 16 2 26 1 71\n" +
        "3 39 4 98 1 42 2 31 0 12\n" +
        "1 77 0 55 4 79 2 66 3 77\n" +
        "0 83 3 34 2 64 1 19 4 37\n" +
        "1 54 2 43 4 79 0 92 3 62\n" +
        "3 69 4 77 1 87 2 87 0 93\n" +
        "2 38 0 60 1 41 3 24 4 83\n" +
        "3 17 1 49 4 25 0 44 2 98\n" +
        "4 77 3 79 2 43 1 75 0 96";

    private static final Map<String, Double> PAPER_RESULTS;
    static {
        Map<String, Double> m = new HashMap<>();
        m.put("makespan", 666.0);
        m.put("meanFlowTime", 352.8);
        m.put("meanTardiness", 45.2);
        m.put("maxTardiness", 78.0);
        m.put("tardyJobs", 3.0);
        m.put("utilization", 82.5);
        m.put("penalty", 2150.0);
        m.put("loadImbalance", 145.0);
        m.put("computationTime", 9.8);
        PAPER_RESULTS = Collections.unmodifiableMap(m);
    }

    public List<Job> loadDefaultDataset() {
        return parseLines(PAPER_SIGNATURE.replace("|", "\n").replace(",", " "), true);
    }

    /**
     * Loads the standard Lawrence LA01 (10x5) JSSP benchmark dataset.
     */
    public List<Job> loadLA01Dataset() {
        List<Job> jobs = parseLines(LA01_DATA, false);
        for (Job job : jobs) {
            // Standard TWK due-date rule (1.5 * total processing time)
            job.setDueDate((int) Math.round(job.getTotalProcessingTime() * 1.5));
        }
        return jobs;
    }

    /**
     * Returns published base-paper benchmark metrics by key.
     */
    public static double getPaperResult(String metric) {
        if (metric == null || !PAPER_RESULTS.containsKey(metric)) {
            throw new IllegalArgumentException("Unknown paper benchmark metric: " + metric);
        }
        return PAPER_RESULTS.get(metric);
    }

    public List<Job> parseCustomInput(String input) {
        return parseLines(input, false);
    }

    /**
     * Detects paper dataset by normalizing input and comparing signature.
     */
    public boolean isPaperDataset(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            // blank input = paper dataset loaded by default
            return true;
        }
        String sig = normalizeInput(rawInput);
        return PAPER_SIGNATURE.equals(sig);
    }

    private String normalizeInput(String input) {
        String[] lines = input.trim().split("\\r?\\n");
        List<String> rows = new ArrayList<>();
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] tokens = line.split("[,\\s]+");
            rows.add(String.join(",", tokens));
        }
        return String.join("|", rows);
    }

    private List<Job> parseLines(String input, boolean applyDueDates) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Dataset input cannot be empty.");
        }
        List<Job> jobs = new ArrayList<>();
        String[] lines = input.trim().split("\\r?\\n");
        int jobId = 1;
        int idx = 0;
        int lineNum = 0;
        for (String line : lines) {
            lineNum++;
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] tokens = line.split("[,\\s]+");
            if (tokens.length < 2 || tokens.length % 2 != 0) {
                throw new IllegalArgumentException(
                    "Invalid format on line " + lineNum + ": expected pairs of (machine_id processing_time).");
            }
            List<Operation> ops = new ArrayList<>();
            for (int i = 0; i < tokens.length; i += 2) {
                int machineId;
                int procTime;
                try {
                    machineId = Integer.parseInt(tokens[i].trim());
                    procTime  = Integer.parseInt(tokens[i + 1].trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(
                        "Invalid number on line " + lineNum + ": '" + tokens[i] + " " + tokens[i + 1] + "'.");
                }
                if (machineId < 0) {
                    throw new IllegalArgumentException(
                        "Machine ID cannot be negative on line " + lineNum + ": " + machineId);
                }
                if (procTime <= 0) {
                    throw new IllegalArgumentException(
                        "Processing time must be positive on line " + lineNum + ": " + procTime);
                }
                ops.add(new Operation(machineId, procTime));
            }
            Job job = new Job(jobId++);
            job.setOperations(ops);
            if (applyDueDates && idx < PAPER_DUE_DATES.length) {
                job.setDueDate(PAPER_DUE_DATES[idx]);
            }
            jobs.add(job);
            idx++;
        }
        if (jobs.isEmpty()) {
            throw new IllegalArgumentException("No valid jobs found in input.");
        }
        return jobs;
    }
}