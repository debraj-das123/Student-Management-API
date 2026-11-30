# Student Management API (`student-service`)

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

A RESTful backend service for managing student records, built with **Java 21**, **Spring Boot**, **Spring Data JPA**, and **PostgreSQL**, packaged with **Docker** and **Docker Compose**.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Architecture](#project-architecture)
- [Getting Started](#getting-started)
  - [Option 1: Run with Docker Compose (Recommended)](#option-1-run-with-docker-compose-recommended)
  - [Option 2: Run Locally with Maven](#option-2-run-locally-with-maven)
- [Configuration](#configuration)
- [API Reference](#api-reference)
  - [Create Student](#create-student)
  - [Get All Students](#get-all-students)
  - [Get Student by ID](#get-student-by-id)
  - [Update Student](#update-student)
  - [Delete Student](#delete-student)
- [Error Handling](#error-handling)
- [Running Tests](#running-tests)

---

## Features

- Full **CRUD** REST API for student records (`/api/student`)
- **Request validation** via Jakarta Bean Validation (`@NotBlank`, `@Email`)
- **Duplicate prevention** on `email` and `phone` (enforced in both service logic and database unique constraints)
- **Centralized exception handling** with structured JSON error responses (`400`, `404`, `409`)
- **Clean layered architecture** separating controllers, services, repositories, entities, DTOs, mappers, and exception handlers
- **Multi-stage Docker build** and **Docker Compose** setup with PostgreSQL health checks
- **Integration tests** using `@SpringBootTest`, `MockMvc`, and an in-memory H2 database in PostgreSQL mode

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 (Web MVC, Data JPA, Validation) |
| Database | PostgreSQL 17 (runtime), H2 2.3.232 (tests) |
| Build Tool | Maven (via Maven Wrapper `mvnw` / `mvnw.cmd`) |
| Utilities | Lombok |
| Containerization | Docker (multi-stage build), Docker Compose |
| Testing | JUnit 5, Spring Boot Test, MockMvc |

---

## Project Architecture

```text
Student-Management-API/
└── student-service/
    ├── Dockerfile
    ├── docker-compose.yaml
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/
        ├── main/
        │   ├── java/com/example/student_service/
        │   │   ├── StudentServiceApplication.java
        │   │   ├── controller/
        │   │   │   └── StudentController.java       # REST endpoints (/api/student)
        │   │   ├── service/
        │   │   │   └── StudentService.java          # Transactional business & uniqueness logic
        │   │   ├── repository/
        │   │   │   └── StudentRepository.java       # Spring Data JPA repository
        │   │   ├── entity/
        │   │   │   └── Student.java                 # JPA entity (table: student)
        │   │   ├── dto/
        │   │   │   ├── StudentRequest.java          # Validated request payload
        │   │   │   └── StudentResponse.java         # API response payload
        │   │   ├── mapper/
        │   │   │   └── StudentMapper.java           # Entity <-> DTO mapper
        │   │   └── exception/
        │   │       ├── ApiExceptionHandler.java     # Global @RestControllerAdvice
        │   │       ├── StudentNotFoundException.java
        │   │       └── DuplicateStudentException.java
        │   └── resources/
        │       └── application.yaml                 # App & PostgreSQL configuration
        └── test/
            ├── java/com/example/student_service/
            │   └── StudentServiceApplicationTests.java
            └── resources/
                └── application.yaml                 # H2 PostgreSQL-mode test config
```

---

## Getting Started

### Prerequisites

- **Docker & Docker Compose** (for containerized setup)
- **Java 21** and a running **PostgreSQL** instance (only required if running locally without Docker)

Clone the repository and enter the service directory:

```bash
git clone https://github.com/debraj-das123/Student-Management-API.git
cd Student-Management-API/student-service
```

---

### Option 1: Run with Docker Compose (Recommended)

`docker-compose.yaml` starts two containers:
- `postgres-db` (`postgres:17`) on port `5432` with a persistent volume (`postgres-data`) and readiness health check
- `student-app` (built from `Dockerfile`) on port `8080`, waiting until PostgreSQL is healthy

Build and start the stack:

```bash
docker compose up --build -d
```

Useful Docker commands:

```bash
# Check container status
docker compose ps

# Follow application logs
docker compose logs -f student-service

# Stop containers
docker compose down

# Stop containers and remove database volume
docker compose down -v
```

Once running, the API is available at `http://localhost:8080`.

---

### Option 2: Run Locally with Maven

1. Ensure PostgreSQL is running locally and create the database:

   ```sql
   CREATE DATABASE studentdb;
   ```

2. Optionally override datasource environment variables if your local credentials differ from the defaults in `src/main/resources/application.yaml`.

3. Start the application using the Maven Wrapper:

   ```bash
   # Linux / macOS
   ./mvnw spring-boot:run

   # Windows (PowerShell / CMD)
   .\mvnw.cmd spring-boot:run
   ```

---

## Configuration

Application properties in `student-service/src/main/resources/application.yaml` support environment variable overrides:

| Environment Variable | Default Value | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/studentdb` | JDBC connection URL (`jdbc:postgresql://postgres:5432/studentdb` in Docker Compose) |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | `1234` | PostgreSQL password |
| `SERVER_PORT` | `8080` | HTTP port exposed by Spring Boot |

> **Note:** Default credentials (`postgres` / `1234`) are intended for local development and Docker Compose demos. Use secure credentials via environment variables in production environments.

### Database Schema (`student` table)

Hibernate (`ddl-auto: update`) manages the `student` table with the following columns:

| Column | Type | Constraints |
| :--- | :--- | :--- |
| `id` | `BIGINT` | Primary key, auto-generated (`IDENTITY`) |
| `name` | `VARCHAR` | `NOT NULL` |
| `email` | `VARCHAR` | `NOT NULL`, `UNIQUE` |
| `phone` | `VARCHAR` | `NOT NULL`, `UNIQUE` |

---

## API Reference

**Base URL:** `http://localhost:8080`  
**Base Path:** `/api/student`

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/student` | Create a new student | `201 Created` |
| `GET` | `/api/student` | Retrieve all students | `200 OK` |
| `GET` | `/api/student/{id}` | Retrieve a student by ID | `200 OK` |
| `PUT` | `/api/student/{id}` | Update an existing student | `200 OK` |
| `DELETE` | `/api/student/{id}` | Delete a student by ID | `200 OK` |

### Create Student

`POST /api/student`

**Validation rules:**
- `name`: required, non-blank
- `email`: required, non-blank, valid email format, unique
- `phone`: required, non-blank, unique

**Request:**

```bash
curl -X POST http://localhost:8080/api/student \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice",
    "email": "alice@example.com",
    "phone": "01700000001"
  }'
```

**Response (`201 Created`):**

```json
{
  "id": 1,
  "name": "Alice",
  "email": "alice@example.com",
  "phone": "01700000001"
}
```

---

### Get All Students

`GET /api/student`

**Request:**

```bash
curl http://localhost:8080/api/student
```

**Response (`200 OK`):**

```json
[
  {
    "id": 1,
    "name": "Alice",
    "email": "alice@example.com",
    "phone": "01700000001"
  }
]
```

---

### Get Student by ID

`GET /api/student/{id}`

**Request:**

```bash
curl http://localhost:8080/api/student/1
```

**Response (`200 OK`):**

```json
{
  "id": 1,
  "name": "Alice",
  "email": "alice@example.com",
  "phone": "01700000001"
}
```

---

### Update Student

`PUT /api/student/{id}`

Updates `name`, `email`, and `phone` for the student with the given `id`. Keeping the student's own `email` or `phone` is allowed; reusing another student's `email` or `phone` returns `409 Conflict`.

**Request:**

```bash
curl -X PUT http://localhost:8080/api/student/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Updated",
    "email": "alice@example.com",
    "phone": "01700000001"
  }'
```

**Response (`200 OK`):**

```json
{
  "id": 1,
  "name": "Alice Updated",
  "email": "alice@example.com",
  "phone": "01700000001"
}
```

---

### Delete Student

`DELETE /api/student/{id}`

**Request:**

```bash
curl -X DELETE http://localhost:8080/api/student/1
```

**Response (`200 OK`):**

```text
Successfully deleted student
```

---

## Error Handling

All exceptions are handled globally by `ApiExceptionHandler` (`@RestControllerAdvice`) and return JSON responses:

| Status | Scenario | Example Message |
| :--- | :--- | :--- |
| `400 Bad Request` | Bean validation failure (`@Valid`) | `"Validation failed"` (includes `errors` field map) |
| `400 Bad Request` | Invalid path variable type (e.g., `/api/student/abc`) | `"Invalid value for parameter: id"` |
| `404 Not Found` | Student ID does not exist | `"Student not found with id: 1"` |
| `409 Conflict` | Duplicate `email` or `phone` | `"Email already exists"` / `"Phone already exists"` |

**Example Validation Error (`400 Bad Request`):**

```json
{
  "timestamp": "2026-12-01T00:00:00.000",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "name": "name is required",
    "email": "valid email is required",
    "phone": "phone is required"
  }
}
```

**Example Not Found Error (`404 Not Found`):**

```json
{
  "timestamp": "2026-12-01T00:00:00.000",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 99"
}
```

---

## Running Tests

Tests run against an in-memory **H2** database configured in PostgreSQL compatibility mode (`student-service/src/test/resources/application.yaml`), so no external PostgreSQL instance is needed.

```bash
cd student-service

# Linux / macOS
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```
