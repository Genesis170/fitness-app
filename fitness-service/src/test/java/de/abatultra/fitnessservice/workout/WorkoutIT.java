package de.abatultra.fitnessservice.workout;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class WorkoutIT {

    private static final String USER_HEADER = "X-User-Id";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mvc;

    private String createWorkout(UUID userId) throws Exception {
        return mvc.perform(post("/api/v1/workouts")
                        .header(USER_HEADER, userId)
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

        mvc.perform(post(location + "/start").header(USER_HEADER, user))
                .andExpect(status().isOk());
        mvc.perform(post(location + "/start").header(USER_HEADER, user))
                .andExpect(status().isConflict());

        mvc.perform(post(location + "/finish").header(USER_HEADER, user))
                .andExpect(status().isOk());
        mvc.perform(post(location + "/finish").header(USER_HEADER, user))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotFinishWorkoutThatWasNotStarted() throws Exception {
        UUID user = UUID.randomUUID();
        String location = createWorkout(user);

        mvc.perform(post(location + "/finish").header(USER_HEADER, user))
                .andExpect(status().isConflict());
    }

    @Test
    void hidesWorkoutFromOtherUsers() throws Exception {
        String location = createWorkout(UUID.randomUUID());

        mvc.perform(get(location).header(USER_HEADER, UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsWorkoutWithExerciseAndSets() throws Exception {
        String exercise = mvc.perform(post("/api/v1/exercises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Squat","equipment":"BARBELL","muscleGroup":"LEGS"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String exerciseId = JsonPath.read(exercise, "$.id");

        mvc.perform(post("/api/v1/workouts")
                        .header(USER_HEADER, UUID.randomUUID())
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