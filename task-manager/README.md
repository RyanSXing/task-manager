# Task Manager API

A Java 17 Spring Boot 3.4 REST API for managing personal tasks, backed by an H2 in-memory database, with an AI-powered endpoint that turns plain-English descriptions into structured task suggestions.

The AI build transcript for this submission is included in `codexsession.md` in this directory.

## Prerequisites

- Java 17
- Internet access for Maven dependency download and optional AI API calls

## Setup and Run

The app builds and starts with a single command from this directory:

```bash
CLAUDE_API_KEY=your_api_key_here ./mvnw spring-boot:run
```

The API key is supplied only at runtime. It is not stored in source control or in `application.properties`.

The application starts at `http://localhost:8080`.

## What’s Included

- Task CRUD REST API
- AI-powered `POST /tasks/suggest` endpoint
- Minimal HTML UI served by Spring Boot
- H2 in-memory database
- Unit and integration tests runnable with `./mvnw test`

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/tasks` | Create a new task |
| `GET` | `/tasks` | List all tasks |
| `GET` | `/tasks/{id}` | Get a single task |
| `PUT` | `/tasks/{id}` | Update a task |
| `DELETE` | `/tasks/{id}` | Delete a task |
| `POST` | `/tasks/suggest` | Generate a structured task suggestion from plain English |

## Task Model

A task contains:

- `id` — auto-generated `Long`
- `title` — required `String`
- `description` — optional `String`
- `dueDate` — optional `LocalDate`
- `priority` — `LOW`, `MEDIUM`, or `HIGH`
- `status` — `TODO`, `IN_PROGRESS`, or `DONE`
- `createdAt` — auto-generated `Instant`

## AI Endpoint

`POST /tasks/suggest` accepts a free-form description and returns a JSON task suggestion. The response is not persisted automatically; the UI uses it to prefill the task creation form.

Example request:

```json
{
  "description": "Remind me to submit the quarterly report before Friday"
}
```

Example response:

```json
{
  "id": null,
  "title": "Submit Quarterly Report",
  "description": "Prepare and submit the quarterly report before Friday.",
  "dueDate": "2026-04-24",
  "priority": "HIGH",
  "status": "TODO",
  "createdAt": null
}
```

## UI

The app serves a minimal frontend at `http://localhost:8080` that supports:

- viewing all tasks
- creating a task
- calling the AI suggestion endpoint and displaying the result in the form

## H2 Database

The application uses an H2 in-memory database, so no external database setup is required.

The H2 console is disabled by default for safety. If needed locally, enable it at runtime:

```bash
H2_CONSOLE_ENABLED=true CLAUDE_API_KEY=your_api_key_here ./mvnw spring-boot:run
```

Then access `http://localhost:8080/h2-console` with:

- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: blank

## Running Tests

```bash
./mvnw test
```

The test suite includes:

- `TaskServiceImplTest` — unit tests covering each service-layer method
- `TaskControllerIntegrationTest` — Spring Boot integration tests covering each CRUD endpoint end-to-end
- `TaskSuggestionControllerTest` — web-layer test for the AI endpoint with the service mocked
- `ClaudeServiceTest` — unit tests for Claude response parsing and validation
