package de.abatultra.fitnessservice.workout;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Table(name = "workout_sets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutSet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_exercise_id", nullable = false)
    private WorkoutExercise workoutExercise;


    @Setter
    @Column(name = "set_number", nullable = false)
    private int setNumber;

    @Setter
    @Column(nullable = false)
    private int reps;

    @Setter
    @Column(name = "weight_kg", precision = 6, scale = 2)
    private BigDecimal weightKg;

    @Setter
    @Column(nullable = false)
    private boolean completed;


    public WorkoutSet(WorkoutExercise workoutExercise, int setNumber, int reps,
                      BigDecimal weightKg, boolean completed) {
        this.workoutExercise = workoutExercise;
        this.setNumber = setNumber;
        this.reps = reps;
        this.weightKg = weightKg;
        this.completed = completed;
    }
}
