# Switchboard

A feature flag management API built with Java and Spring Boot. Switchboard allows applications to manage feature flags, control their activation, and gradually release features through percentage-based rollouts.

## Features

- Feature flag CRUD operations.
- Multiple application management.
- API Key authentication for consuming applications.
- JWT authentication for administrators.
- Percentage-based feature rollouts.
- Deterministic user-based feature evaluation.
- Redis caching for feature flag configurations.
- Cache eviction when feature flags are updated or deleted.
- Login rate limiting.
- Request validation and centralized exception handling.
- Database versioning and migrations with Flyway.
- Swagger/OpenAPI documentation.
- Automated tests.

## Tech Stack

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- Flyway
- Redis
- Bucket4j
- Maven
- Docker & Docker Compose
- JUnit 5 and Mockito
- H2 (testing)
- Springdoc OpenAPI

## Authentication

Switchboard uses two authentication mechanisms:

**Administrator authentication**
- Administrators authenticate using username and password.
- Successful login returns a JWT token.
- Protected administrative endpoints require a Bearer token.

**Application authentication**
- Each application receives an API Key when registered.
- The API Key is used to authenticate feature flag evaluation requests.
- Only the API Key hash is stored in the database.

## Feature Flag Evaluation

Applications can evaluate a feature flag for a specific user.

The evaluation considers:
- Whether the feature flag is enabled.
- Its configured rollout percentage.
- A deterministic user-based calculation to ensure consistent results for the same user and flag.

## Database Migrations

Switchboard uses Flyway to manage database schema changes.

Migration files are stored in:

`src/main/resources/db/migration`

Each migration is versioned and executed automatically when the application starts.

Example:

```text
V1__create_initial_schema.sql
V2__add_new_column.sql
```

Hibernate uses `ddl-auto=validate` to verify that the database schema matches the application entities.

## API Documentation

Interactive API documentation is available through Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Running the Project

### Prerequisites

- Java 17
- Docker
- Docker Compose

### Environment Variables

Create a `.env` file in the project root and configure the required environment variables:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `ADMIN_USERNAME`
- `ADMIN_PASSWORD`

Use your own credentials and secrets. Do not commit the `.env` file.

### Start the Application

Build and start the services:

```bash
docker compose up --build -d
```

This starts the API, PostgreSQL database, and Redis. Flyway automatically applies pending database migrations.

The API will be available at:

`http://localhost:8080`

## Running Tests

Tests use an in-memory H2 database, so a separate PostgreSQL instance is not required.

Execute the test suite with Maven:

```bash
./mvnw clean test
```
