package de.abatultra.fitnessservice.exercise;

import de.abatultra.fitnessservice.exercise.dto.ExerciseRequest;
import de.abatultra.fitnessservice.exercise.dto.ExerciseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository repository;

    @Transactional(readOnly = true)
    public List<ExerciseResponse> getAll() {
        return repository.findAll().stream()
                .map(ExerciseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExerciseResponse getById(UUID id) {
        return ExerciseResponse.from(findExerciseOrThrow(id));
    }


    @Transactional
    public ExerciseResponse create(ExerciseRequest request) {
        String normalizedName = request.name().trim();

        ensureExerciseDoesNotExists(normalizedName);

        Exercise exercise = new Exercise(
                normalizedName,
                request.equipment(),
                request.muscleGroup()
        );

        exercise = repository.save(exercise);
        log.info("Exercise created: {}", exercise.getId());
        return ExerciseResponse.from(exercise);
    }

    @Transactional
    public ExerciseResponse update(UUID id, ExerciseRequest request) {
        Exercise exercise = findExerciseOrThrow(id);
        String normalizedName = request.name().trim();

        if (!exercise.getName().equalsIgnoreCase(normalizedName)) {
            ensureExerciseDoesNotExists(normalizedName);
        }

        exercise.setName(normalizedName);
        exercise.setEquipment(request.equipment());
        exercise.setMuscleGroup(request.muscleGroup());

        Exercise saved = repository.save(exercise);
        log.info("Exercise updated: {}", saved.getId());
        return ExerciseResponse.from(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Exercise exercise = findExerciseOrThrow(id);
        repository.delete(exercise);
        log.info("Exercise deleted: {}", exercise.getId());
    }


    /******************************************************************
     * Private Helper Methods
     *****************************************************************/

    private Exercise findExerciseOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.debug("No exercise with id {} found", id);
            return new ExerciseNotFoundException("No exercise with id " + id);
        });
    }

    private void ensureExerciseDoesNotExists (String name) {
        if(repository.existsByNameIgnoreCase(name)) {
            log.warn("Exercise with name {} already exists", name);
            throw new ExerciseAlreadyExistsException("Exercise already exists: " + name);
        }
    }

}