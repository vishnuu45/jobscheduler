package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.Operation;
import com.project.jobscheduler.model.ScheduleResult;

@Service
public class FCFSScheduler {

    public ScheduleResult scheduleResult(List<Job> jobs) {
        return ScheduleResult.fromMap("FCFS", schedule(jobs));
    }

    public Map<String, Object> schedule(List<Job> jobs) {
        Map<String, Object> result = new HashMap<>();
        long startTime = System.currentTimeMillis();

        if (jobs == null || jobs.isEmpty()) {
            throw new IllegalArgumentException("No jobs provided for FCFS scheduling.");
        }

        int numMachines = 0;
        for (Job job : jobs) {
            if (job.getOperations() == null) continue;
            for (Operation op : job.getOperations()) {
                if (op.getMachineId() + 1 > numMachines) {
                    numMachines = op.getMachineId() + 1;
                }
            }
        }
        if (numMachines <= 0) {
            throw new IllegalArgumentException("Jobs must contain at least one operation.");
        }

        int[] machineReady    = new int[numMachines];
        int[] jobCompletion   = new int[jobs.size()];
        int[] machineWorkload = new int[numMachines];
        List<Map<String, Object>> gantt = new ArrayList<>();

        int jobIdx = 0;
        for (Job job : jobs) {
            int jobReady = job.getReleaseTime();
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
            jobCompletion[jobIdx++] = jobReady;
        }

        // Metric 1: Makespan
        int makespan = 0;
        double totalFlowTime = 0.0;
        for (int i = 0; i < jobs.size(); i++) {
            int t = jobCompletion[i];
            if (t > makespan) makespan = t;
            totalFlowTime += (t - jobs.get(i).getReleaseTime());
        }
        double meanFlowTime = totalFlowTime / jobs.size();

        // Metric 2: Penalty = tardiness ONLY = sum(max(0, Cj - dj))
        double penalty = 0;
        double maxTardiness = 0;
        int tardyJobs = 0;
        for (int i = 0; i < jobs.size(); i++) {
            int due = jobs.get(i).getDueDate();
            if (due > 0) {
                double tardiness = Math.max(0, jobCompletion[i] - due);
                penalty += tardiness;
                if (tardiness > maxTardiness) maxTardiness = tardiness;
                if (tardiness > 0) tardyJobs++;
            }
        }
        double meanTardiness = penalty / jobs.size();

        // Metric 3: Load Imbalance = sum|Wm - avg|
        double totalProcTime = 0;
        for (int w : machineWorkload) totalProcTime += w;
        double avg = totalProcTime / numMachines;
        double loadImbalance = 0;
        for (int w : machineWorkload) loadImbalance += Math.abs(w - avg);
        double utilization = makespan > 0 ? (totalProcTime / (numMachines * (double) makespan)) * 100.0 : 0.0;

        // Machine workload for chart
        List<Map<String, Object>> workloadData = new ArrayList<>();
        for (int m = 0; m < numMachines; m++) {
            Map<String, Object> wd = new HashMap<>();
            wd.put("machine",  "M" + (m + 1));
            wd.put("workload", machineWorkload[m]);
            workloadData.add(wd);
        }

        // Paper metrics + extended schedule metrics + chart data
        result.put("algorithm",           "FCFS");
        result.put("makespan",            (double) makespan);
        result.put("penalty",             penalty);
        result.put("loadImbalance",       loadImbalance);
        result.put("meanFlowTime",        meanFlowTime);
        result.put("meanTardiness",       meanTardiness);
        result.put("maxTardiness",        maxTardiness);
        result.put("tardyJobs",           (double) tardyJobs);
        result.put("utilization",         utilization);
        result.put("computationTime",     (System.currentTimeMillis() - startTime) / 1000.0);
        result.put("ganttData",           gantt);
        result.put("machineWorkloadData", workloadData);
        return result;
    }
}