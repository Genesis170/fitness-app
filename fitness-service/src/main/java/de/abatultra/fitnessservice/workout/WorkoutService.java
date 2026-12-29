package de.abatultra.fitnessservice.workout;

import de.abatultra.fitnessservice.exercise.ExerciseRepository;
import de.abatultra.fitnessservice.workout.dto.CreateWorkoutRequest;
import de.abatultra.fitnessservice.workout.dto.WorkoutResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository Workoutrepository;
    private final ExerciseRepository exerciseRepository;


    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAll(UUID userId) {
        return Workoutrepository.findByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .map(WorkoutResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutResponse getById(UUID id, UUID userId) {
        return WorkoutResponse.from(findOrThrow(id, userId));
    }




    /******************************************************************
     * Private Helper Methods
     *****************************************************************/

    private Workout findOrThrow(UUID id, UUID userId) {
        return Workoutrepository.findByIdAndUserId(id, userId).orElseThrow(() -> {
            log.debug("Workout with id {} not found", id);
            return new WorkoutNotFoundException("Workout with id " + id + " not found");
        });
    }


}
