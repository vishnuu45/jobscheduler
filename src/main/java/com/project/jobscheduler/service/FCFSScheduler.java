package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.Operation;

@Service
public class FCFSScheduler {

    public Map<String, Object> schedule(List<Job> jobs) {
        Map<String, Object> result = new HashMap<>();
        long startTime = System.currentTimeMillis();

        if (jobs == null || jobs.isEmpty()) {
            result.put("error", "No jobs");
            return result;
        }

        int numMachines = 0;
        for (Job job : jobs)
            for (Operation op : job.getOperations())
                if (op.getMachineId() + 1 > numMachines) numMachines = op.getMachineId() + 1;

        int[] machineReady    = new int[numMachines];
        int[] jobCompletion   = new int[jobs.size()];
        int[] machineWorkload = new int[numMachines];
        List<Map<String, Object>> gantt = new ArrayList<>();

        for (Job job : jobs) {
            int jobReady = 0;
            for (Operation op : job.getOperations()) {
                int mach  = op.getMachineId();
                int start = Math.max(jobReady, machineReady[mach]);
                int end   = start + op.getProcessingTime();
                machineReady[mach]     = end;
                machineWorkload[mach] += op.getProcessingTime();
                jobReady               = end;
                Map<String, Object> g = new HashMap<>();
                g.put("job",     "Job " + job.getId());
                g.put("machine", "M" + (mach + 1));
                g.put("start",   start);
                g.put("end",     end);
                gantt.add(g);
            }
            jobCompletion[job.getId() - 1] = jobReady;
        }

        // Metric 1: Makespan
        int makespan = 0;
        for (int t : jobCompletion) if (t > makespan) makespan = t;

        // Metric 2: Penalty = tardiness ONLY = sum(max(0, Cj - dj))
        double penalty = 0;
        for (int i = 0; i < jobs.size(); i++) {
            int due = jobs.get(i).getDueDate();
            if (due > 0) {
                penalty += Math.max(0, jobCompletion[i] - due);
            }
        }

        // Metric 3: Load Imbalance = sum|Wm - avg|
        double avg = 0;
        for (int w : machineWorkload) avg += w;
        avg /= numMachines;
        double loadImbalance = 0;
        for (int w : machineWorkload) loadImbalance += Math.abs(w - avg);

        // Machine workload for chart
        List<Map<String, Object>> workloadData = new ArrayList<>();
        for (int m = 0; m < numMachines; m++) {
            Map<String, Object> wd = new HashMap<>();
            wd.put("machine",  "M" + (m + 1));
            wd.put("workload", machineWorkload[m]);
            workloadData.add(wd);
        }

        System.out.println("FCFS -> Makespan=" + makespan
                + " Penalty=" + String.format("%.0f", penalty)
                + " LoadImb=" + String.format("%.1f", loadImbalance));

        // Only 4 paper metrics + chart data
        result.put("algorithm",           "FCFS");
        result.put("makespan",            (double) makespan);
        result.put("penalty",             penalty);
        result.put("loadImbalance",       loadImbalance);
        result.put("computationTime",     (System.currentTimeMillis() - startTime) / 1000.0);
        result.put("ganttData",           gantt);
        result.put("machineWorkloadData", workloadData);
        return result;
    }
}