# Fitness App

Backend service for managing training exercises and (planned) workouts.

## Status
- [x] Create, read, update, and delete exercises
- [x] PostgreSQL with Flyway migrations
- [x] Integration tests in CI (GitHub Actions)
- [ ] Workouts and sets
- [ ] Authentication with Keycloak
- [ ] Kubernetes, Prometheus, Grafana

## Tech Stack
Java 21, Spring Boot, PostgreSQL, Flyway, Testcontainers, Docker Compose

## Getting Started
Prerequisites: Java and Docker

```bash
docker compose up -d
cd fitness-service
./mvnw spring-boot:run