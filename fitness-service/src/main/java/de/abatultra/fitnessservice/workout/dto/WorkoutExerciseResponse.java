package de.abatultra.fitnessservice.workout.dto;

import de.abatultra.fitnessservice.workout.WorkoutExercise;

import java.util.List;
import java.util.UUID;

public record WorkoutExerciseResponse(

        UUID id,
        UUID exerciseId,
        String exerciseName,
        int position,
        List<WorkoutSetResponse> sets


) {

    public static WorkoutExerciseResponse from(WorkoutExercise we) {
        return new WorkoutExerciseResponse(
                we.getId(),
                we.getExercise().getId(),
                we.getExercise().getName(),
                we.getPosition(),
                we.getSets().stream().map(WorkoutSetResponse::from).toList());
    }

}
