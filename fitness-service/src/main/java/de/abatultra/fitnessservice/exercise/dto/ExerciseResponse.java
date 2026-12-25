package de.abatultra.fitnessservice.exercise.dto;

import de.abatultra.fitnessservice.exercise.Equipment;
import de.abatultra.fitnessservice.exercise.Exercise;
import de.abatultra.fitnessservice.exercise.MuscleGroup;

import java.util.UUID;

public record ExerciseResponse(

        UUID id,
        String name,
        Equipment equipment,
        MuscleGroup muscleGroup

) {

    public static ExerciseResponse from(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getName(),
                exercise.getEquipment(),
                exercise.getMuscleGroup()
        );
    }
}
