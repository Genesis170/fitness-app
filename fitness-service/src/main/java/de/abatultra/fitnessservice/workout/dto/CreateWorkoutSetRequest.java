package de.abatultra.fitnessservice.workout.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateWorkoutSetRequest(

        @Positive int reps,
        @PositiveOrZero @Digits(integer = 4, fraction = 2) BigDecimal weightKg,
        boolean completed

) { }
