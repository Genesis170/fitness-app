package de.abatultra.fitnessservice.workout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateWorkoutExerciseRequest(

        @NotNull UUID exerciseId,
        List<@NotNull @Valid CreateWorkoutSetRequest> sets

) { }
