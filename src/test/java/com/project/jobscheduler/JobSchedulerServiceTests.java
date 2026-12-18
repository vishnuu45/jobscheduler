package com.project.jobscheduler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.project.jobscheduler.model.ComparisonMetric;
import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.model.ScheduleResult;
import com.project.jobscheduler.service.BasePaperGA;
import com.project.jobscheduler.service.ComparisonService;
import com.project.jobscheduler.service.DatasetLoader;
import com.project.jobscheduler.service.EnhancedGA;
import com.project.jobscheduler.service.FCFSScheduler;

@SpringBootTest
class JobSchedulerServiceTests {

    @Autowired private DatasetLoader datasetLoader;
    @Autowired private FCFSScheduler fcfsScheduler;
    @Autowired private BasePaperGA basePaperGA;
    @Autowired private EnhancedGA enhancedGA;
    @Autowired private ComparisonService comparisonService;

    @Test
    void testDefaultAndLA01DatasetLoading() {
        List<Job> defaultJobs = datasetLoader.loadDefaultDataset();
        assertEquals(12, defaultJobs.size());
        assertEquals(6, defaultJobs.get(0).getOperations().size());
        assertTrue(defaultJobs.get(0).getDueDate() > 0);

        List<Job> la01Jobs = datasetLoader.loadLA01Dataset();
        assertEquals(10, la01Jobs.size());
        assertEquals(5, la01Jobs.get(0).getOperations().size());
        assertTrue(la01Jobs.get(0).getDueDate() > 0);

        assertEquals(666.0, DatasetLoader.getPaperResult("makespan"));
        assertThrows(IllegalArgumentException.class, () -> DatasetLoader.getPaperResult("nonexistent"));
    }

    @Test
    void testPaperDatasetDetectionAndValidation() {
        assertTrue(datasetLoader.isPaperDataset(null));
        assertTrue(datasetLoader.isPaperDataset("   "));

        String commaSample =
            "0,45,1,30,2,60,3,25,4,40,5,35\n" +
            "1,75,2,55,3,40,0,60,4,30,5,45\n" +
            "2,85,3,50,4,70,1,45,0,55,5,65\n" +
            "3,95,4,40,5,80,0,35,1,50,2,45\n" +
            "4,65,5,55,0,45,1,70,2,60,3,50\n" +
            "5,75,0,60,1,55,2,80,3,45,4,70\n" +
            "0,55,1,65,2,75,3,85,4,45,5,60\n" +
            "1,80,2,70,3,60,4,50,5,90,0,40\n" +
            "2,90,3,55,4,65,5,75,0,45,1,70\n" +
            "3,70,4,85,5,60,0,50,1,80,2,55\n" +
            "4,60,5,75,0,85,1,55,2,70,3,65\n" +
            "5,50,0,70,1,60,2,85,3,55,4,75";
        assertTrue(datasetLoader.isPaperDataset(commaSample));

        assertThrows(IllegalArgumentException.class, () -> datasetLoader.parseCustomInput(""));
        assertThrows(IllegalArgumentException.class, () -> datasetLoader.parseCustomInput("0 10 1"));
        assertThrows(IllegalArgumentException.class, () -> datasetLoader.parseCustomInput("0 abc"));
        assertThrows(IllegalArgumentException.class, () -> datasetLoader.parseCustomInput("-1 10"));
        assertThrows(IllegalArgumentException.class, () -> datasetLoader.parseCustomInput("0 0"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testSchedulersAndGanttConsistency() {
        List<Job> jobs = datasetLoader.loadDefaultDataset();

        ScheduleResult fcfs = fcfsScheduler.scheduleResult(jobs);
        ScheduleResult ga = enhancedGA.scheduleResult(jobs);

        assertTrue(fcfs.getMakespan() > 0);
        assertTrue(ga.getMakespan() > 0);
        assertTrue(ga.getMakespan() <= fcfs.getMakespan());
        assertEquals(72, fcfs.getGanttData().size());
        assertEquals(72, ga.getGanttData().size());
        assertEquals(200, ga.getConvergenceData().size());
        assertTrue(ga.getUtilization() > 0 && ga.getUtilization() <= 100.0);

        for (Map<String, Object> item : ga.getGanttData()) {
            int start = ((Number) item.get("start")).intValue();
            int end = ((Number) item.get("end")).intValue();
            assertTrue(end > start);
            assertNotNull(item.get("job"));
            assertNotNull(item.get("machine"));
        }

        ScheduleResult paper = basePaperGA.scheduleResult(jobs);
        assertEquals(666, paper.getMakespan());
        assertFalse(paper.getGanttData().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testComparisonService() {
        Map<String, Object> all = comparisonService.compareAllAlgorithms();
        List<ComparisonMetric> metrics = (List<ComparisonMetric>) all.get("metrics");
        assertNotNull(metrics);
        assertEquals(6, metrics.size());
        assertNotNull(all.get("fcfsGantt"));
        assertNotNull(all.get("paperGaGantt"));
        assertNotNull(all.get("enhancedGaGantt"));
        assertNotNull(all.get("convergence"));
        assertNotNull(all.get("boxPlot"));

        Map<String, Object> paperCmp = comparisonService.compareWithPaper();
        List<Map<String, Object>> paperMetrics = (List<Map<String, Object>>) paperCmp.get("metrics");
        assertEquals(6, paperMetrics.size());
    }
}
