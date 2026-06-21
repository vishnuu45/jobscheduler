package com.project.jobscheduler.model;

public class ComparisonMetric {
    private String name;
    private double fcfsValue;
    private double paperGaValue;
    private double enhancedGaValue;
    private double improvement;
    
    public ComparisonMetric(String name, double fcfsValue, double paperGaValue, double enhancedGaValue) {
        this.name = name;
        this.fcfsValue = fcfsValue;
        this.paperGaValue = paperGaValue;
        this.enhancedGaValue = enhancedGaValue;
        this.improvement = ((paperGaValue - enhancedGaValue) / paperGaValue) * 100;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public double getFcfsValue() { return fcfsValue; }
    public void setFcfsValue(double fcfsValue) { this.fcfsValue = fcfsValue; }
    
    public double getPaperGaValue() { return paperGaValue; }
    public void setPaperGaValue(double paperGaValue) { this.paperGaValue = paperGaValue; }
    
    public double getEnhancedGaValue() { return enhancedGaValue; }
    public void setEnhancedGaValue(double enhancedGaValue) { this.enhancedGaValue = enhancedGaValue; }
    
    public double getImprovement() { return improvement; }
    public void setImprovement(double improvement) { this.improvement = improvement; }
}