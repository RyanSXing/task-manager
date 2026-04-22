# Backend Engineering Intern Take-Home Submission

This repository contains:

- `task-manager/` — the Spring Boot 3.4 Java 17 task manager application
- `codexsession.md` — the full AI build transcript
- `claudesession.md` — a short note clarifying that Claude memory files in this workspace were empty and not used as the build transcript

## Run

From the repository root:

```bash
cd task-manager && CLAUDE_API_KEY=your_api_key_here ./mvnw spring-boot:run
```

The app starts at `http://localhost:8080`.

## Test

From the repository root:

```bash
cd task-manager && ./mvnw test
```

## Reviewer Notes

- The API includes full task CRUD endpoints plus `POST /tasks/suggest`, which turns a plain-English description into a structured task suggestion using Anthropic Claude.
- A minimal HTML UI is served by the app and supports viewing tasks, creating tasks, and invoking the AI suggestion endpoint.
- The project uses an H2 in-memory database, so no external database setup is required.

Full setup and API details are in [task-manager/README.md](/Users/rsxing/Eularity%20Project/task-manager/README.md:1).
