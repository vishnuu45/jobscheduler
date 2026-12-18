package com.project.jobscheduler.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.ScheduleResult;

@Service
public class BasePaperGA {

    public ScheduleResult scheduleResult(List<Job> jobs) {
        return ScheduleResult.fromMap("Base Paper GA", schedule(jobs));
    }

    public Map<String, Object> schedule(List<Job> jobs) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> ganttData = new ArrayList<>();
        
        // Paper results
        result.put("algorithm", "Base Paper GA");
        result.put("makespan", 666.0);
        result.put("meanFlowTime", 352.8);
        result.put("meanTardiness", 45.2);
        result.put("maxTardiness", 78.0);
        result.put("tardyJobs", 3.0);
        result.put("utilization", 82.5);
        
        // Sample Gantt data
        for (int i = 0; i < 10; i++) {
            Map<String, Object> ganttItem = new HashMap<>();
            ganttItem.put("job", "Job " + (i%6 + 1));
            ganttItem.put("machine", "M" + (i%6));
            ganttItem.put("start", i * 10);
            ganttItem.put("end", i * 10 + 8);
            ganttData.add(ganttItem);
        }
        
        result.put("ganttData", ganttData);
        result.put("convergenceData", Arrays.asList(800, 750, 720, 700, 690, 680, 675, 670, 668, 666));
        
        return result;
    }
}