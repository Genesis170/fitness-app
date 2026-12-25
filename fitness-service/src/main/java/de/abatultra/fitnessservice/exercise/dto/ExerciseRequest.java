package de.abatultra.fitnessservice.exercise.dto;

import de.abatultra.fitnessservice.exercise.Equipment;
import de.abatultra.fitnessservice.exercise.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExerciseRequest(

        @NotBlank @Size(max = 50) String name,
        @NotNull Equipment equipment,
        @NotNull MuscleGroup muscleGroup
) { }
