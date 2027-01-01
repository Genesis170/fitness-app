package de.abatultra.fitnessservice.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ExerciseIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mvc;

    private ResultActions create(String name) throws Exception {
        return mvc.perform(post("/api/v1/exercises")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"%s","equipment":"BARBELL","muscleGroup":"CHEST"}
                        """.formatted(name)));
    }

    @Test
    void createsExerciseAndRejectsDuplicate() throws Exception {
        create("Bankdrücken")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        create("bankdrücken").andExpect(status().isConflict());
    }

    @Test
    void rejectsBlankName() throws Exception {
        create("").andExpect(status().isBadRequest());
    }

    @Test
    void returns404ForUnknownId() throws Exception {
        mvc.perform(get("/api/v1/exercises/{id}", UUID.randomUUID())
                .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsRequestWithoutToken() throws Exception {
        mvc.perform(get("/api/v1/exercises"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsCreatingExerciseWithoutAdminRole() throws Exception {
        mvc.perform(post("/api/v1/exercises")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Curl","equipment":"DUMBBELL","muscleGroup":"BICEPS"}
                            """))
                .andExpect(status().isForbidden());
    }

}