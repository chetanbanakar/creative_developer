package com.chetanbanakar.portfolio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chetanbanakar.portfolio.controller.ProfileController;
import com.chetanbanakar.portfolio.controller.ProjectController;
import com.chetanbanakar.portfolio.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {ProfileController.class, ProjectController.class})
@Import(ProfileService.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsProfileSummary() throws Exception {
        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engineer").value("Chetan Banakar"))
                .andExpect(jsonPath("$.coreStack[0]").value("Java 8/17"));
    }

    @Test
    void returnsThreeProjectsIncludingEzyForms() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[2].id").value("ezy-forms"));
    }

    @Test
    void returnsNotFoundForUnknownProject() throws Exception {
        mockMvc.perform(get("/api/v1/projects/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
