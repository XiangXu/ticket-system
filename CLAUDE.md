# Ticket System

A project for practicing multi-agent collaboration. Angular → Spring Boot → Oracle, run with Docker Compose.

## Directories

| Directory | Contents | Owning agent |
|---|---|---|
| `contracts/openapi.yaml` | API contract between frontend and backend | orchestrator |
| `docs/tasks/` | Tasks and acceptance criteria | orchestrator |
| `docs/design/` | Page specs | designer |
| `db/migration/` | Flyway scripts | db |
| `backend/` | Spring Boot API | backend |
| `frontend/` | Angular pages | frontend |

`.claude/hooks/guard_paths.py` enforces the directory permissions.

## Rules

- Change the contract first, then the code.
- One `feature/` branch per task; the user merges it into main.
- Commit message format: `<directory>: <what was done>`, such as `backend: implement the create ticket endpoint`.
- Never commit `.env` or any secrets.
- Never say a test passed if you did not run it.

## Commands

- Start everything: `docker compose up --build`
- Backend tests: `cd backend && mvn verify`
- Frontend tests: `cd frontend && npm test -- --watch=false`
