package de.abatultra.fitnessservice.workout.dto;

import de.abatultra.fitnessservice.workout.WorkoutSet;

import java.math.BigDecimal;
import java.util.UUID;

public record WorkoutSetResponse(

        UUID id,
        int setNumber,
        int reps,
        BigDecimal weightKg,
        boolean completed


) {

    public static WorkoutSetResponse from(WorkoutSet set) {
        return new WorkoutSetResponse(
                set.getId(),
                set.getSetNumber(),
                set.getReps(),
                set.getWeightKg(),
                set.isCompleted());
    }
}
