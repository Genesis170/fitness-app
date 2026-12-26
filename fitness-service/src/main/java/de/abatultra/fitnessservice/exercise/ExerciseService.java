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

        if(repository.existsByNameIgnoreCase(normalizedName)) {
            log.warn("Exercise with name {} already exists", normalizedName);
            throw new ExerciseAlreadyExistsException("Exercise already exists: " + normalizedName);
        }

        Exercise exercise = new Exercise(
                normalizedName,
                request.equipment(),
                request.muscleGroup()
        );

        exercise = repository.save(exercise);
        log.info("Exercise created: {}", exercise.getId());
        return ExerciseResponse.from(exercise);
    }



    /******************************************************************
     * Private Helper Methods
     *****************************************************************/

    public Exercise findExerciseOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> {
            log.debug("No exercise with id {} found", id);
            return new ExerciseNotFoundException("No exercise with id " + id);
        });
    }

}