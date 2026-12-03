package com.nutriplan.backend.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the app exactly like "./mvnw spring-boot:run -Dspring-boot.run.profiles=demo". */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DemoModeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demoAdminCanLogInAndIsAdmin() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("""
                                {"email": "admin@nutriplan.demo", "password": "demo1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ADMIN"));
    }

    @Test
    void demoUserCanLogInAndAlreadyHasAProfile() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("""
                                {"email": "user@nutriplan.demo", "password": "demo1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.dailyCalories").value(1694));
    }

    @Test
    void demoUserHasFourWeeksOfWeights() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON)
                        .content("""
                                {"email": "user@nutriplan.demo", "password": "demo1234"}
                                """))
                .andReturn().getResponse().getContentAsString();
        String token = com.jayway.jsonpath.JsonPath.read(response, "$.token");

        mockMvc.perform(get("/api/weights").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[3].weightKg").value(68.0));
    }
}
