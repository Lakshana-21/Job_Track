package com.jobtrack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobtrack.application.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class JobTrackApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JobApplicationRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private String applicationJson(String company, String role, String status) throws Exception {
        return mapper.createObjectNode()
                .put("company", company)
                .put("role", role)
                .put("location", "Remote")
                .put("status", status)
                .put("appliedDate", "2026-12-29")
                .put("notes", "Submitted online")
                .toString();
    }

    @Test
    void createsAndListsApplications() throws Exception {
        mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson("Acme", "Java Developer", "APPLIED")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company").value("Acme"));

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].role").value("Java Developer"));
    }

    @Test
    void updatesAndDeletesApplication() throws Exception {
        String created = mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson("Acme", "Developer", "APPLIED")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode item = mapper.readTree(created);
        long id = item.get("id").asLong();

        mvc.perform(put("/api/applications/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson("Globex", "Backend Engineer", "INTERVIEW")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("Globex"))
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        mvc.perform(delete("/api/applications/" + id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/applications/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void dashboardReturnsStatusTotals() throws Exception {
        mvc.perform(post("/api/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson("Acme", "Developer", "APPLIED")))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/applications/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.TOTAL").value(1))
                .andExpect(jsonPath("$.APPLIED").value(1))
                .andExpect(jsonPath("$.INTERVIEW").value(0));
    }

    @Test
    void rejectsInvalidApplication() throws Exception {
        mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"\",\"role\":\"\",\"status\":\"APPLIED\",\"appliedDate\":\"2026-12-29\"}"))
                .andExpect(status().isBadRequest());
    }
}
