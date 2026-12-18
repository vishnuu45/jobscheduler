package com.project.jobscheduler;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class HomeControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHealthAndPublicPagesAndStaticAssets() throws Exception {
        mockMvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Optimizing Job Scheduling")));

        mockMvc.perform(get("/input"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Enter Dataset")));

        mockMvc.perform(get("/css/style.css"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/js/charts.js"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/webjars/bootstrap/5.3.3/css/bootstrap.min.css"))
            .andExpect(status().isOk());
    }

    @Test
    void testPaperDatasetWorkflowAndNavigation() throws Exception {
        // Without session, /comparison redirects to /input
        mockMvc.perform(get("/comparison"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/input"));

        // Run with blank input -> loads default 12x6 paper dataset
        MvcResult runResult = mockMvc.perform(post("/run").param("inputData", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("comparison"))
            .andExpect(model().attribute("isPaperDataset", true))
            .andExpect(model().attributeExists("metrics", "fcfsGantt", "gaGantt", "convergence"))
            .andReturn();

        MockHttpSession session = (MockHttpSession) runResult.getRequest().getSession(false);
        assert session != null;

        // Revisit /comparison via GET with session
        mockMvc.perform(get("/comparison").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("comparison"))
            .andExpect(model().attributeExists("metrics", "fcfsGantt", "gaGantt"));

        // Visit /paper-comparison, /theory, and /gantt
        mockMvc.perform(get("/paper-comparison").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("paper-comparison"));

        mockMvc.perform(get("/theory").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("theory"));

        mockMvc.perform(get("/gantt").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("gantt"))
            .andExpect(content().string(containsString("Enhanced GA")));

        mockMvc.perform(get("/gantt").param("algo", "fcfs").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("gantt"))
            .andExpect(content().string(containsString("FCFS")));
    }

    @Test
    void testCustomDatasetAndInvalidInputHandling() throws Exception {
        String customInput = "0 20 1 30 2 15\n1 25 0 15 2 20\n2 10 1 20 0 30";
        MvcResult runResult = mockMvc.perform(post("/run").param("inputData", customInput))
            .andExpect(status().isOk())
            .andExpect(view().name("comparison"))
            .andExpect(model().attribute("isPaperDataset", false))
            .andReturn();

        MockHttpSession session = (MockHttpSession) runResult.getRequest().getSession(false);
        assert session != null;

        // Custom dataset redirects from /paper-comparison to /theory
        mockMvc.perform(get("/paper-comparison").session(session))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/theory"));

        // Invalid dataset returns to input view with error message
        mockMvc.perform(post("/run").param("inputData", "0 abc 1 20"))
            .andExpect(status().isOk())
            .andExpect(view().name("input"))
            .andExpect(model().attributeExists("error"));
    }

    @Test
    void testCompareApiEndpoint() throws Exception {
        mockMvc.perform(get("/api/compare"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.metrics").isArray())
            .andExpect(jsonPath("$.metrics.length()").value(6));
    }
}
