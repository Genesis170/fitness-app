package de.abatultra.fitnessservice.workout;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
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
class WorkoutIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mvc;

    private JwtRequestPostProcessor userJwt(UUID userId) {
        return jwt().jwt(j -> j.subject(userId.toString()));
    }

    private JwtRequestPostProcessor adminJwt(UUID userId) {
        return jwt()
                .jwt(j -> j.subject(userId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private String createWorkout(UUID userId) throws Exception {
        return mvc.perform(post("/api/v1/workouts")
                        .with(userJwt(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Push Day"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void startsAndFinishesWorkoutOnlyOnce() throws Exception {
        UUID user = UUID.randomUUID();
        String location = createWorkout(user);

        mvc.perform(post(location + "/start").with(userJwt(user)))
                .andExpect(status().isOk());
        mvc.perform(post(location + "/start").with(userJwt(user)))
                .andExpect(status().isConflict());

        mvc.perform(post(location + "/finish").with(userJwt(user)))
                .andExpect(status().isOk());
        mvc.perform(post(location + "/finish").with(userJwt(user)))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotFinishWorkoutThatWasNotStarted() throws Exception {
        UUID user = UUID.randomUUID();
        String location = createWorkout(user);

        mvc.perform(post(location + "/finish").with(userJwt(user)))
                .andExpect(status().isConflict());
    }

    @Test
    void hidesWorkoutFromOtherUsers() throws Exception {
        UUID owner = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();
        String location = createWorkout(owner);

        mvc.perform(get(location).with(userJwt(otherUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsWorkoutWithExerciseAndSets() throws Exception {
        UUID user = UUID.randomUUID();

        String exercise = mvc.perform(post("/api/v1/exercises")
                        .with(adminJwt(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Squat","equipment":"BARBELL","muscleGroup":"LEGS"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String exerciseId = JsonPath.read(exercise, "$.id");

        mvc.perform(post("/api/v1/workouts")
                        .with(userJwt(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Leg Day","exercises":[{"exerciseId":"%s",
                                 "sets":[{"reps":8,"weightKg":100,"completed":false}]}]}
                                """.formatted(exerciseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exercises[0].position").value(1))
                .andExpect(jsonPath("$.exercises[0].sets[0].setNumber").value(1));
    }
}