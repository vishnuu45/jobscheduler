package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.ComparisonMetric;
import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.ScheduleResult;

@Service
public class ComparisonService {
    
    @Autowired
    private DatasetLoader datasetLoader;
    
    @Autowired
    private FCFSScheduler fcfsScheduler;
    
    @Autowired
    private BasePaperGA basePaperGA;
    
    @Autowired
    private EnhancedGA enhancedGA;
    
    public Map<String, Object> compareAllAlgorithms() {
        Map<String, Object> comparison = new HashMap<>();
        
        // Load dataset
        List<Job> jobs = datasetLoader.loadLA01Dataset();
        
        // Run all algorithms
        ScheduleResult fcfsResult = fcfsScheduler.schedule(jobs);
        ScheduleResult paperResult = basePaperGA.schedule(jobs);
        ScheduleResult enhancedResult = enhancedGA.schedule(jobs);
        
        // Create comparison metrics
        List<ComparisonMetric> metrics = Arrays.asList(
            new ComparisonMetric("Makespan", 
                fcfsResult.getMakespan(), 
                DatasetLoader.getPaperResult("makespan"),
                enhancedResult.getMakespan()),
            new ComparisonMetric("Mean Flow Time", 
                fcfsResult.getMeanFlowTime(), 
                DatasetLoader.getPaperResult("meanFlowTime"),
                enhancedResult.getMeanFlowTime()),
            new ComparisonMetric("Mean Tardiness", 
                fcfsResult.getMeanTardiness(), 
                DatasetLoader.getPaperResult("meanTardiness"),
                enhancedResult.getMeanTardiness()),
            new ComparisonMetric("Max Tardiness", 
                fcfsResult.getMaxTardiness(), 
                DatasetLoader.getPaperResult("maxTardiness"),
                enhancedResult.getMaxTardiness()),
            new ComparisonMetric("Tardy Jobs", 
                fcfsResult.getTardyJobs(), 
                DatasetLoader.getPaperResult("tardyJobs"),
                enhancedResult.getTardyJobs()),
            new ComparisonMetric("Utilization (%)", 
                fcfsResult.getUtilization(), 
                DatasetLoader.getPaperResult("utilization"),
                enhancedResult.getUtilization())
        );
        
        comparison.put("metrics", metrics);
        comparison.put("fcfsGantt", fcfsResult.getGanttData());
        comparison.put("paperGaGantt", paperResult.getGanttData());
        comparison.put("enhancedGaGantt", enhancedResult.getGanttData());
        comparison.put("convergence", enhancedResult.getConvergenceData());
        comparison.put("boxPlot", enhancedResult.getBoxPlotData());
        
        return comparison;
    }
    
    public Map<String, Object> compareWithPaper() {
        Map<String, Object> comparison = new HashMap<>();
        
        List<Job> jobs = datasetLoader.loadLA01Dataset();
        ScheduleResult enhancedResult = enhancedGA.schedule(jobs);
        
        List<Map<String, Object>> metrics = new ArrayList<>();
        
        String[] metricNames = {
            "Makespan", "Mean Flow Time", "Mean Tardiness", 
            "Max Tardiness", "Tardy Jobs", "Utilization"
        };
        
        String[] metricKeys = {
            "makespan", "meanFlowTime", "meanTardiness", 
            "maxTardiness", "tardyJobs", "utilization"
        };
        
        double[] ourValues = {
            enhancedResult.getMakespan(),
            enhancedResult.getMeanFlowTime(),
            enhancedResult.getMeanTardiness(),
            enhancedResult.getMaxTardiness(),
            enhancedResult.getTardyJobs(),
            enhancedResult.getUtilization()
        };
        
        for (int i = 0; i < metricNames.length; i++) {
            Map<String, Object> metric = new HashMap<>();
            metric.put("name", metricNames[i]);
            metric.put("paper", DatasetLoader.getPaperResult(metricKeys[i]));
            metric.put("our", ourValues[i]);
            
            double improvement;
            if (i == 5) { // Utilization - higher is better
                improvement = ((ourValues[i] - DatasetLoader.getPaperResult(metricKeys[i])) 
                              / DatasetLoader.getPaperResult(metricKeys[i])) * 100;
            } else {
                improvement = ((DatasetLoader.getPaperResult(metricKeys[i]) - ourValues[i]) 
                              / DatasetLoader.getPaperResult(metricKeys[i])) * 100;
            }
            metric.put("improvement", improvement);
            
            metrics.add(metric);
        }
        
        comparison.put("metrics", metrics);
        comparison.put("ganttData", enhancedResult.getGanttData());
        comparison.put("convergence", enhancedResult.getConvergenceData());
        comparison.put("boxPlot", enhancedResult.getBoxPlotData());
        
        return comparison;
    }
}