package de.abatultra.fitnessservice.workout;

import de.abatultra.fitnessservice.exercise.Exercise;
import de.abatultra.fitnessservice.exercise.ExerciseNotFoundException;
import de.abatultra.fitnessservice.exercise.ExerciseRepository;
import de.abatultra.fitnessservice.workout.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;


    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAll(UUID userId) {
        return workoutRepository.findByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .map(WorkoutResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutResponse getById(UUID id, UUID userId) {
        return WorkoutResponse.from(findOrThrow(id, userId));
    }

    //TODO NEEDS TO BE REFACTORED
    @Transactional
    public WorkoutResponse create(UUID userId, CreateWorkoutRequest request) {

        int position = 1;
        Workout workout = new Workout(userId, request.name().trim(), request.note());

        List<CreateWorkoutExerciseRequest> exerciseRequests =
                request.exercises() == null ? List.of() : request.exercises();

        for (CreateWorkoutExerciseRequest exerciseRequest : exerciseRequests) {
            Exercise exercise = exerciseRepository.findById(exerciseRequest.exerciseId())
                    .orElseThrow(() -> new ExerciseNotFoundException(
                            "No exercise with id " + exerciseRequest.exerciseId()));
            WorkoutExercise workoutExercise = new WorkoutExercise(exercise, position++);

            List<CreateWorkoutSetRequest> setRequests =
                    exerciseRequest.sets() == null ? List.of() : exerciseRequest.sets();

            int setNumber = 1;
            for(CreateWorkoutSetRequest set : setRequests) {
                workoutExercise.addSet(new WorkoutSet(workoutExercise, setNumber++,
                        set.reps(), set.weightKg(), set.completed()));
            }

            workout.addExercise(workoutExercise);

        }

        return WorkoutResponse.from(workoutRepository.save(workout));

    }

    @Transactional
    public void delete(UUID workoutId, UUID userId) {
        Workout workout = findOrThrow(workoutId, userId);
        workoutRepository.delete(workout);
        log.info("Workout with id {} has been deleted", workoutId);
    }

    @Transactional
    public WorkoutResponse start(UUID workoutId, UUID userId) {
        Workout workout = findOrThrow(workoutId, userId);
        workout.start(Instant.now());
        log.info("Workout {} has started", workoutId);
        workoutRepository.save(workout);
        return WorkoutResponse.from(workout);

    }

    @Transactional
    public WorkoutResponse finish(UUID workoutId, UUID userId) {
        Workout workout = findOrThrow(workoutId, userId);
        workout.finish(Instant.now());
        log.info("Workout {} has finished", workoutId);
        workoutRepository.save(workout);
        return WorkoutResponse.from(workout);

    }



    /******************************************************************
     * Private Helper Methods
     *****************************************************************/

    private Workout findOrThrow(UUID id, UUID userId) {
        return workoutRepository.findByIdAndUserId(id, userId).orElseThrow(() -> {
            log.debug("Workout with id {} not found", id);
            return new WorkoutNotFoundException("Workout with id " + id + " not found");
        });
    }


}
