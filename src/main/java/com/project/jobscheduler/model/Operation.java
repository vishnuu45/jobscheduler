package com.project.jobscheduler.model;

public class Operation {
    private int machineId;
    private int processingTime;
    private int startTime;
    private int endTime;

    public Operation(int machineId, int processingTime) {
        this.machineId = machineId;
        this.processingTime = processingTime;
    }

    public int getMachineId() { return machineId; }
    public void setMachineId(int machineId) { this.machineId = machineId; }
    public int getProcessingTime() { return processingTime; }
    public void setProcessingTime(int processingTime) { this.processingTime = processingTime; }
    public int getStartTime() { return startTime; }
    public void setStartTime(int startTime) { this.startTime = startTime; }
    public int getEndTime() { return endTime; }
    public void setEndTime(int endTime) { this.endTime = endTime; }
}