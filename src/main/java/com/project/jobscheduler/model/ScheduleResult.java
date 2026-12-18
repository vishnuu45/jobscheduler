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
    private double penalty;
    private double loadImbalance;
    private double computationTime;
    private List<Map<String, Object>> ganttData;
    private List<Double> convergenceData;
    private List<Map<String, Object>> machineWorkloadData;
    private Map<String, List<Double>> boxPlotData;
    private Map<String, Double> metrics;
    
    public ScheduleResult() {
        this.ganttData = new ArrayList<>();
        this.convergenceData = new ArrayList<>();
        this.machineWorkloadData = new ArrayList<>();
        this.boxPlotData = new HashMap<>();
        this.metrics = new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    public static ScheduleResult fromMap(String defaultAlgorithm, Map<String, Object> map) {
        ScheduleResult res = new ScheduleResult();
        if (map == null) {
            res.setAlgorithm(defaultAlgorithm);
            return res;
        }
        Object alg = map.get("algorithm");
        res.setAlgorithm(alg != null ? alg.toString() : defaultAlgorithm);
        res.setMakespan((int) Math.round(toDouble(map.get("makespan"))));
        res.setMeanFlowTime(toDouble(map.get("meanFlowTime")));
        res.setMeanTardiness(toDouble(map.get("meanTardiness")));
        res.setMaxTardiness(toDouble(map.get("maxTardiness")));
        res.setTardyJobs((int) Math.round(toDouble(map.get("tardyJobs"))));
        res.setUtilization(toDouble(map.get("utilization")));
        res.setPenalty(toDouble(map.get("penalty")));
        res.setLoadImbalance(toDouble(map.get("loadImbalance")));
        res.setComputationTime(toDouble(map.get("computationTime")));

        if (map.get("ganttData") instanceof List<?>) {
            res.setGanttData((List<Map<String, Object>>) map.get("ganttData"));
        }
        if (map.get("convergenceData") instanceof List<?>) {
            List<Double> conv = new ArrayList<>();
            for (Object item : (List<?>) map.get("convergenceData")) {
                if (item instanceof Number) {
                    conv.add(((Number) item).doubleValue());
                }
            }
            res.setConvergenceData(conv);
        }
        if (map.get("machineWorkloadData") instanceof List<?>) {
            res.setMachineWorkloadData((List<Map<String, Object>>) map.get("machineWorkloadData"));
        }
        if (map.get("boxPlotData") instanceof Map<?, ?>) {
            res.setBoxPlotData((Map<String, List<Double>>) map.get("boxPlotData"));
        }
        return res;
    }

    private static double toDouble(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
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

    public double getPenalty() { return penalty; }
    public void setPenalty(double penalty) {
        this.penalty = penalty;
        this.metrics.put("penalty", penalty);
    }

    public double getLoadImbalance() { return loadImbalance; }
    public void setLoadImbalance(double loadImbalance) {
        this.loadImbalance = loadImbalance;
        this.metrics.put("loadImbalance", loadImbalance);
    }

    public double getComputationTime() { return computationTime; }
    public void setComputationTime(double computationTime) {
        this.computationTime = computationTime;
        this.metrics.put("computationTime", computationTime);
    }
    
    public List<Map<String, Object>> getGanttData() { return ganttData; }
    public void setGanttData(List<Map<String, Object>> ganttData) { this.ganttData = ganttData; }
    
    public List<Double> getConvergenceData() { return convergenceData; }
    public void setConvergenceData(List<Double> convergenceData) { this.convergenceData = convergenceData; }

    public List<Map<String, Object>> getMachineWorkloadData() { return machineWorkloadData; }
    public void setMachineWorkloadData(List<Map<String, Object>> machineWorkloadData) { this.machineWorkloadData = machineWorkloadData; }
    
    public Map<String, List<Double>> getBoxPlotData() { return boxPlotData; }
    public void setBoxPlotData(Map<String, List<Double>> boxPlotData) { this.boxPlotData = boxPlotData; }
    
    public Map<String, Double> getMetrics() { return metrics; }
}