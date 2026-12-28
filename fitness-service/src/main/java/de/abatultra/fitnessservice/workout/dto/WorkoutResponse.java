package de.abatultra.fitnessservice.workout.dto;

import de.abatultra.fitnessservice.workout.Workout;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkoutResponse(

        UUID id,
        String name,
        String note,
        Instant startedAt,
        Instant endedAt,
        List<WorkoutExerciseResponse> exercises

) {

    public static WorkoutResponse from(Workout w) {
        return new WorkoutResponse(
                w.getId(),
                w.getName(),
                w.getNote(),
                w.getStartedAt(),
                w.getEndedAt(),
                w.getExercises().stream().map(WorkoutExerciseResponse::from).toList());
    }

}
