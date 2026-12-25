package de.abatultra.fitnessservice.exercise;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {

    List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup);
    List<Exercise> findByEquipment(Equipment equipment);

    boolean existsByNameIgnoreCase(String name);

}
