package de.abatultra.fitnessservice.workout;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "workouts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Setter
    @Column(nullable = false, length = 50)
    private String name;

    @Setter
    @Size(max = 200)
    @Column(length = 200)
    private String note;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<WorkoutExercise> exercises = new ArrayList<>();



    public Workout(UUID userId, String name, String note) {
        this.userId = userId;
        this.name = name;
        this.note = note;
    }

    public void addExercise(WorkoutExercise e) {
        exercises.add(e);
        e.setWorkout(this);
    }

    public void removeExercise(WorkoutExercise e) {
        exercises.remove(e);
        e.setWorkout(null);
    }

    public void start(Instant time) {
        if (startedAt != null) throw new IllegalStateException("Workout already started");
        this.startedAt = time;
    }

    public void finish(Instant time) {
        if (endedAt != null) throw new IllegalStateException("Workout already finished");
        if (startedAt == null) throw new IllegalStateException("Workout not started yet");
        if (time.isBefore(startedAt)) throw new IllegalArgumentException("End before start");
        this.endedAt = time;
    }

}
