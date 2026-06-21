package com.project.jobscheduler.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.jobscheduler.model.Job;
import com.project.jobscheduler.service.DatasetLoader;
import com.project.jobscheduler.service.EnhancedGA;
import com.project.jobscheduler.service.FCFSScheduler;

@Controller
public class HomeController {
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
    @Autowired private DatasetLoader datasetLoader;

    @GetMapping("/")      public String index()     { return "index"; }
    @GetMapping("/input") public String inputPage() { return "input"; }

    @PostMapping("/run")
    public String runScheduler(@RequestParam(value="inputData", required=false) String inputData,
                               Model model, HttpSession session) {
        try {
            boolean isCustomInput = (inputData != null && !inputData.trim().isEmpty());

            // DETECT paper dataset from raw string BEFORE parsing
            boolean isPaper = datasetLoader.isPaperDataset(isCustomInput ? inputData : null);
            System.out.println(">>> isPaper=" + isPaper + " isCustom=" + isCustomInput);

            List<Job> jobs;
            if (isCustomInput) {
                jobs = datasetLoader.parseCustomInput(inputData);
            } else {
                jobs = datasetLoader.loadDefaultDataset();
            }

            if (jobs == null || jobs.isEmpty()) {
                model.addAttribute("error", "No valid jobs found in input");
                return "input";
            }

            int numJobs = jobs.size();
            int numMachines = jobs.stream()
                    .flatMap(j -> j.getOperations().stream())
                    .mapToInt(op -> op.getMachineId()).max().orElse(0) + 1;

            Map<String, Object> fcfsResult = new FCFSScheduler().schedule(jobs);
            Map<String, Object> gaResult   = new EnhancedGA().schedule(jobs);

            // Store metrics in session
            sess(session, "fcfsMakespan",  fcfsResult, "makespan");
            sess(session, "fcfsPenalty",   fcfsResult, "penalty");
            sess(session, "fcfsLoadImb",   fcfsResult, "loadImbalance");
            sess(session, "fcfsCompTime",  fcfsResult, "computationTime");
            sess(session, "gaMakespan",    gaResult,   "makespan");
            sess(session, "gaPenalty",     gaResult,   "penalty");
            sess(session, "gaLoadImb",     gaResult,   "loadImbalance");
            sess(session, "gaCompTime",    gaResult,   "computationTime");

            // Chart data
            session.setAttribute("fcfsGantt",       fcfsResult.getOrDefault("ganttData",           new ArrayList<>()));
            session.setAttribute("gaGantt",         gaResult.getOrDefault("ganttData",             new ArrayList<>()));
            session.setAttribute("convergenceData", gaResult.getOrDefault("convergenceData",       new ArrayList<>()));
            session.setAttribute("fcfsWorkload",    fcfsResult.getOrDefault("machineWorkloadData", new ArrayList<>()));
            session.setAttribute("gaWorkload",      gaResult.getOrDefault("machineWorkloadData",   new ArrayList<>()));
            session.setAttribute("numJobs",         numJobs);
            session.setAttribute("numMachines",     numMachines);
            session.setAttribute("datasetInfo",     numJobs + " Jobs x " + numMachines + " Machines");

            // Store isPaper — this drives navigation in all pages
            session.setAttribute("isPaperDataset", isPaper);

            // Model
            model.addAttribute("metrics",        buildMetrics(fcfsResult, gaResult));
            model.addAttribute("fcfsGantt",      fcfsResult.getOrDefault("ganttData",           new ArrayList<>()));
            model.addAttribute("gaGantt",        gaResult.getOrDefault("ganttData",             new ArrayList<>()));
            model.addAttribute("convergence",    gaResult.getOrDefault("convergenceData",       new ArrayList<>()));
            model.addAttribute("fcfsWorkload",   fcfsResult.getOrDefault("machineWorkloadData", new ArrayList<>()));
            model.addAttribute("gaWorkload",     gaResult.getOrDefault("machineWorkloadData",   new ArrayList<>()));
            model.addAttribute("numJobs",        numJobs);
            model.addAttribute("numMachines",    numMachines);
            model.addAttribute("datasetInfo",    numJobs + " Jobs x " + numMachines + " Machines");
            model.addAttribute("isPaperDataset", isPaper);

            return "comparison";

        } catch (Exception e) {
            logger.error("Scheduler error:", e);
            model.addAttribute("error", "Error: " + e.getMessage());
            return "input";
        }
    }

    private void sess(HttpSession s, String k, Map<String, Object> m, String mk) {
        s.setAttribute(k, ((Number) m.getOrDefault(mk, 0.0)).doubleValue());
    }

    private List<Map<String, Object>> buildMetrics(Map<String, Object> fcfs, Map<String, Object> ga) {
        List<Map<String, Object>> list = new ArrayList<>();
        addM(list, "Makespan (min)",       fcfs, ga, "makespan");
        addM(list, "Penalty Points (min)", fcfs, ga, "penalty");
        addM(list, "Load Imbalance (min)", fcfs, ga, "loadImbalance");
        addM(list, "Computation Time (s)", fcfs, ga, "computationTime");
        return list;
    }

    private void addM(List<Map<String, Object>> list, String name,
                      Map<String, Object> fcfs, Map<String, Object> ga, String key) {
        double fv  = ((Number) fcfs.getOrDefault(key, 0.0)).doubleValue();
        double gv  = ((Number) ga.getOrDefault(key, 0.0)).doubleValue();
        double imp = fv > 0 ? (fv - gv) / fv * 100 : 0;
        Map<String, Object> m = new HashMap<>();
        m.put("name",        name);
        m.put("fcfsValue",   Math.round(fv * 10.0) / 10.0);
        m.put("gaValue",     Math.round(gv * 10.0) / 10.0);
        m.put("improvement", Math.round(imp * 10.0) / 10.0);
        list.add(m);
    }

    @GetMapping("/comparison")
    public String cmp(HttpSession s, Model m) {
        if (s.getAttribute("fcfsMakespan") == null) return "redirect:/input";
        addSess(s, m);
        return "comparison";
    }

    @GetMapping("/paper-comparison")
    public String pc(HttpSession s, Model m) {
        if (s.getAttribute("fcfsMakespan") == null) return "redirect:/input";
        Boolean isPaper = (Boolean) s.getAttribute("isPaperDataset");
        if (isPaper == null || !isPaper) return "redirect:/theory";
        addSess(s, m);
        return "paper-comparison";
    }

    @GetMapping("/theory")
    public String th(HttpSession s, Model m) {
        if (s.getAttribute("fcfsMakespan") == null) return "redirect:/input";
        addSess(s, m);
        return "theory";
    }

    private void addSess(HttpSession s, Model m) {
        m.addAttribute("datasetInfo",    s.getAttribute("datasetInfo"));
        m.addAttribute("numJobs",        s.getAttribute("numJobs"));
        m.addAttribute("numMachines",    s.getAttribute("numMachines"));
        m.addAttribute("isPaperDataset", s.getAttribute("isPaperDataset"));
    }
}