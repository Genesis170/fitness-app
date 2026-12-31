package de.abatultra.fitnessservice.workout;

import de.abatultra.fitnessservice.workout.dto.CreateWorkoutRequest;
import de.abatultra.fitnessservice.workout.dto.WorkoutResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public ResponseEntity<List<WorkoutResponse>> getAll(@AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(service.getAll(userIdFrom(jwt)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponse> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.getById(id, userIdFrom(jwt)));
    }

    @PostMapping
    public ResponseEntity<WorkoutResponse> create(
            @Valid @RequestBody CreateWorkoutRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        WorkoutResponse created = service.create(userIdFrom(jwt), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<WorkoutResponse> start(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.start(id, userIdFrom(jwt)));
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<WorkoutResponse> finish(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.finish(id, userIdFrom(jwt)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        service.delete(id, userIdFrom(jwt));
        return ResponseEntity.noContent().build();

    }



    private UUID userIdFrom(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

}
