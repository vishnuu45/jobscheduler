package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.List;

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

    public List<Job> loadDefaultDataset() {
        return parseLines(PAPER_SIGNATURE.replace("|", "\n").replace(",", " "), true);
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
        System.out.println(">>> Input signature : " + sig.substring(0, Math.min(60, sig.length())));
        System.out.println(">>> Paper signature : " + PAPER_SIGNATURE.substring(0, 60));
        return PAPER_SIGNATURE.equals(sig);
    }

    private String normalizeInput(String input) {
        StringBuilder sb = new StringBuilder();
        String[] lines = input.trim().split("\\r?\\n");
        List<String> rows = new ArrayList<>();
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] tokens = line.split("\\s+");
            rows.add(String.join(",", tokens));
        }
        return String.join("|", rows);
    }

    private List<Job> parseLines(String input, boolean applyDueDates) {
        List<Job> jobs = new ArrayList<>();
        String[] lines = input.trim().split("\\r?\\n");
        int jobId = 1;
        int idx = 0;
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] tokens = line.split("[,\\s]+");
            if (tokens.length < 2 || tokens.length % 2 != 0) continue;
            List<Operation> ops = new ArrayList<>();
            for (int i = 0; i < tokens.length; i += 2) {
                int machineId = Integer.parseInt(tokens[i].trim());
                int procTime  = Integer.parseInt(tokens[i + 1].trim());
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
        return jobs;
    }
}