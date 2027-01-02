# Fitness App

Backend service for managing training exercises and workouts.

## Status
- [x] Create, read, update, and delete exercises
- [x] Create, start, finish, and delete workouts with sets
- [x] PostgreSQL with Flyway migrations
- [x] Integration tests in CI (GitHub Actions)
- [x] Multi-stage Docker build for `fitness-service`
- [x] Authentication with Keycloak
- [ ] Kubernetes, Prometheus, Grafana

## Tech Stack
Java 21, Spring Boot, Spring Security, PostgreSQL, Flyway, Keycloak,
Testcontainers, Docker Compose

## Getting Started
Prerequisite: Docker

```bash
docker compose up --build
```

- API: `http://localhost:8080/api/v1`
- Keycloak: `http://localhost:8081` (admin / admin)

### Local development
Requires Java 21.

```bash
docker compose up -d postgres keycloak
cd fitness-service
./mvnw spring-boot:run
```

## Authentication
All API requests require `Authorization: Bearer <token>`.

| User | Password | Role |
|---|---|---|
| `testuser` | `test` | `ADMIN` |
| `ben` | `test` | none |

> **Local development only:** these credentials and the password grant must not
> be used in production.

```bash
curl -X POST http://localhost:8081/realms/fitness/protocol/openid-connect/token \
  -d client_id=fitness-api \
  -d grant_type=password \
  -d username=testuser \
  -d password=test
```

Use the `access_token` from the response. It expires after a few minutes.

## API

### Exercises (`/api/v1/exercises`)
| Method | Path | Description | Role |
|---|---|---|---|
| GET | `/` | List all exercises | any user |
| GET | `/{id}` | Get one exercise | any user |
| POST | `/` | Create an exercise | `ADMIN` |
| PUT | `/{id}` | Update an exercise | `ADMIN` |
| DELETE | `/{id}` | Delete an exercise | `ADMIN` |

```json
{ "name": "Bench Press", "equipment": "BARBELL", "muscleGroup": "CHEST" }
```

### Workouts (`/api/v1/workouts`)
Users can only access their own workouts.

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