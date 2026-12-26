package dev.freshersforge.goal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GoalApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsRoadmapTracksProgressAndSuggestsNextAction() throws Exception {
        String response = mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ship a Java API","focus":"Java and Spring Boot","hoursPerWeek":5}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps", hasSize(4)))
                .andExpect(jsonPath("$.steps[0].detail")
                        .value(org.hamcrest.Matchers.containsString("README")))
                .andExpect(jsonPath("$.steps[3].title").value("Publish a complete feature"))
                .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.JsonNode goal =
                new com.fasterxml.jackson.databind.ObjectMapper().readTree(response);
        long goalId = goal.get("id").asLong();
        long firstStepId = goal.get("steps").get(0).get("id").asLong();

        mockMvc.perform(get("/api/goals/{id}/next", goalId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.step.id").value(firstStepId));

        mockMvc.perform(patch("/api/goals/{goalId}/steps/{stepId}/complete", goalId, firstStepId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        mockMvc.perform(get("/api/goals/{id}/next", goalId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.step.position").value(2));
    }

    @Test
    void rejectsInvalidWeeklyHours() throws Exception {
        mockMvc.perform(post("/api/goals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Learn","focus":"Java","hoursPerWeek":100}
                                """))
                .andExpect(status().isBadRequest());
    }
}
