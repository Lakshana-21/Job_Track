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

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:jobtrack-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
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
    void clientCannotChooseAnExistingIdWhenCreating() throws Exception {
        String first = mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson("First Co", "Developer", "APPLIED")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long firstId = mapper.readTree(first).get("id").asLong();

        String maliciousPayload = mapper.createObjectNode()
                .put("id", firstId)
                .put("company", "Second Co")
                .put("role", "Engineer")
                .put("status", "APPLIED")
                .put("appliedDate", "2026-12-29")
                .toString();
        mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maliciousPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(firstId)));

        mvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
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
    void rejectsPartialUpdateInsteadOfResettingMissingFields() throws Exception {
        String created = mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applicationJson("Acme", "Developer", "INTERVIEW")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(created).get("id").asLong();

        mvc.perform(put("/api/applications/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"Changed Co\",\"role\":\"Changed Role\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/applications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("Acme"))
                .andExpect(jsonPath("$.status").value("INTERVIEW"));
    }

    @Test
    void rejectsInvalidApplication() throws Exception {
        mvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"company\":\"\",\"role\":\"\",\"status\":\"APPLIED\",\"appliedDate\":\"2026-12-29\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchAndStatusFiltersWorkTogether() throws Exception {
        mvc.perform(post("/api/applications").contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson("Acme", "Java Developer", "APPLIED"))).andExpect(status().isCreated());
        mvc.perform(post("/api/applications").contentType(MediaType.APPLICATION_JSON)
                .content(applicationJson("Globex", "Java Developer", "INTERVIEW"))).andExpect(status().isCreated());

        mvc.perform(get("/api/applications").param("search", "Java").param("status", "INTERVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].company").value("Globex"));
    }
}
