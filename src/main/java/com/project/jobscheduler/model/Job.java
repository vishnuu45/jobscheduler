package com.project.jobscheduler.model;

import java.util.ArrayList;
import java.util.List;

public class Job {
    private int id;
    private List<Operation> operations;
    private int dueDate;
    private int releaseTime;
    private int priority;

    public Job(int id) {
        this.id = id;
        this.operations = new ArrayList<>();
        this.dueDate = 0;
        this.releaseTime = 0;
        this.priority = 1;
    }

    public void addOperation(int machineId, int processingTime) {
        operations.add(new Operation(machineId, processingTime));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public List<Operation> getOperations() { return operations; }
    public void setOperations(List<Operation> operations) { this.operations = operations; }
    public int getDueDate() { return dueDate; }
    public void setDueDate(int dueDate) { this.dueDate = dueDate; }
    public int getReleaseTime() { return releaseTime; }
    public void setReleaseTime(int releaseTime) { this.releaseTime = releaseTime; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public int getTotalProcessingTime() {
        return operations.stream().mapToInt(Operation::getProcessingTime).sum();
    }
}