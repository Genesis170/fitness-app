package de.abatultra.fitnessservice.workout;

import de.abatultra.fitnessservice.workout.dto.CreateWorkoutRequest;
import de.abatultra.fitnessservice.workout.dto.WorkoutResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/workouts")
@RestController
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService service;

    @GetMapping
    public ResponseEntity<List<WorkoutResponse>> getAll(@RequestHeader("X-User-Id") UUID userId){
        return ResponseEntity.ok(service.getAll(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponse> getById(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(service.getById(id, userId));
    }

    @PostMapping
    public ResponseEntity<WorkoutResponse> create(
            @Valid @RequestBody CreateWorkoutRequest request,
            @RequestHeader("X-User-Id") UUID userId) {

        WorkoutResponse created = service.create(userId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<WorkoutResponse> start(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(service.start(id, userId));
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<WorkoutResponse> finish(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(service.finish(id, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        service.delete(id, userId);
        return ResponseEntity.noContent().build();

    }




}
