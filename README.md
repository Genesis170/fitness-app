# Fitness App

Backend service for managing training exercises and workouts.

## Status
- [x] Create, read, update, and delete exercises
- [x] Create, start, finish, and delete workouts with sets
- [x] PostgreSQL with Flyway migrations
- [x] Integration tests for exercises in CI (GitHub Actions)
- [x] Multi-stage Docker build for `fitness-service`
- [x] Integration tests for workouts
- [x] Authentication with Keycloak
- [ ] Kubernetes, Prometheus, Grafana

## Tech Stack
Java 21, Spring Boot, PostgreSQL, Flyway, Testcontainers, Docker, Docker Compose

## Getting Started
Prerequisite: Docker

```bash
docker compose up --build
```

The API is available at `http://localhost:8080/api/v1`.

### Local development
Requires Java 21.

```bash
docker compose up -d postgres
cd fitness-service
./mvnw spring-boot:run
```

## API

### Exercises (`/api/v1/exercises`)
| Method | Path | Description |
|---|---|---|
| GET | `/` | List all exercises |
| GET | `/{id}` | Get one exercise |
| POST | `/` | Create an exercise |
| PUT | `/{id}` | Update an exercise |
| DELETE | `/{id}` | Delete an exercise |

```json
{ "name": "Bench Press", "equipment": "BARBELL", "muscleGroup": "CHEST" }
```

### Workouts (`/api/v1/workouts`)
All requests require the header `Authorization: Bearer <token>`.

> **Development only:** the header is not verified. It will be replaced by the
> user ID from the Keycloak token.

| Method | Path | Description |
|---|---|---|
| GET | `/` | List your workouts |
| GET | `/{id}` | Get one workout |
| POST | `/` | Create a workout |
| POST | `/{id}/start` | Start a workout |
| POST | `/{id}/finish` | Finish a workout |
| DELETE | `/{id}` | Delete a workout |

```json
{
  "name": "Push Day",
  "note": "Heavy bench",
  "exercises": [
    {
      "exerciseId": "<exercise-id>",
      "sets": [{ "reps": 8, "weightKg": 80, "completed": false }]
    }
  ]
}
```

## Tests
Requires Java 21 and a running Docker daemon.

```bash
cd fitness-service
./mvnw verify
```