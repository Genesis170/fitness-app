package de.abatultra.fitnessservice.workout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;


public record WorkoutRequest(

        @NotBlank @Size(max = 50) String name,
        @Size(max = 200) String note,
        List<@Valid CreateWorkoutExerciseRequest> exercises



) { }
