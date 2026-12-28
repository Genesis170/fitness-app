# Fitness App

Backend service for managing training exercises and (planned) workouts.

## Status
- [x] Create, read, update, and delete exercises
- [x] PostgreSQL with Flyway migrations
- [x] Integration tests in CI (GitHub Actions)
- [x] Multi-stage Docker build for `fitness-service`
- [x] Workouts and sets
- [ ] Authentication with Keycloak
- [ ] Kubernetes, Prometheus, Grafana

## Tech Stack
Java 21, Spring Boot, PostgreSQL, Flyway, Testcontainers, Docker, Docker Compose

## Getting Started
Prerequisite: Docker

```bash
docker compose up --build
```

The API is available at `http://localhost:8080/api/v1/exercises`.

### Local development
Requires Java 21.

```bash
docker compose up -d postgres
cd fitness-service
./mvnw spring-boot:run
```

## API
Base path: `/api/v1/exercises`

| Method | Path | Description |
|---|---|---|
| GET | `/` | List all exercises |
| GET | `/{id}` | Get one exercise |
| POST | `/` | Create an exercise |
| PUT | `/{id}` | Update an exercise |
| DELETE | `/{id}` | Delete an exercise |

Example body:

```json
{
  "name": "Bench Press",
  "equipment": "BARBELL",
  "muscleGroup": "CHEST"
}
```

## Tests
Requires Java 21 and a running Docker daemon.

```bash
cd fitness-service
./mvnw verify
```