package com.project.jobscheduler.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleResult {
    private String algorithm;
    private int makespan;
    private double meanFlowTime;
    private double meanTardiness;
    private double maxTardiness;
    private int tardyJobs;
    private double utilization;
    private List<Map<String, Object>> ganttData;
    private List<Double> convergenceData;
    private Map<String, List<Double>> boxPlotData;
    private Map<String, Double> metrics;
    
    public ScheduleResult() {
        this.ganttData = new ArrayList<>();
        this.convergenceData = new ArrayList<>();
        this.boxPlotData = new HashMap<>();
        this.metrics = new HashMap<>();
    }
    
    // Getters and Setters
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    
    public int getMakespan() { return makespan; }
    public void setMakespan(int makespan) { 
        this.makespan = makespan;
        this.metrics.put("makespan", (double) makespan);
    }
    
    public double getMeanFlowTime() { return meanFlowTime; }
    public void setMeanFlowTime(double meanFlowTime) { 
        this.meanFlowTime = meanFlowTime;
        this.metrics.put("meanFlowTime", meanFlowTime);
    }
    
    public double getMeanTardiness() { return meanTardiness; }
    public void setMeanTardiness(double meanTardiness) { 
        this.meanTardiness = meanTardiness;
        this.metrics.put("meanTardiness", meanTardiness);
    }
    
    public double getMaxTardiness() { return maxTardiness; }
    public void setMaxTardiness(double maxTardiness) { 
        this.maxTardiness = maxTardiness;
        this.metrics.put("maxTardiness", maxTardiness);
    }
    
    public int getTardyJobs() { return tardyJobs; }
    public void setTardyJobs(int tardyJobs) { 
        this.tardyJobs = tardyJobs;
        this.metrics.put("tardyJobs", (double) tardyJobs);
    }
    
    public double getUtilization() { return utilization; }
    public void setUtilization(double utilization) { 
        this.utilization = utilization;
        this.metrics.put("utilization", utilization);
    }
    
    public List<Map<String, Object>> getGanttData() { return ganttData; }
    public void setGanttData(List<Map<String, Object>> ganttData) { this.ganttData = ganttData; }
    
    public List<Double> getConvergenceData() { return convergenceData; }
    public void setConvergenceData(List<Double> convergenceData) { this.convergenceData = convergenceData; }
    
    public Map<String, List<Double>> getBoxPlotData() { return boxPlotData; }
    public void setBoxPlotData(Map<String, List<Double>> boxPlotData) { this.boxPlotData = boxPlotData; }
    
    public Map<String, Double> getMetrics() { return metrics; }
}