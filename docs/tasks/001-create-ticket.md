# 001 Create ticket (backend)

**Assigned to:** db (V2 migration only), backend, frontend (English translation only), then reviewer. No other agents in this round.

## What to do

Implement `createTicket` and `getTicket` from the contract. The `tickets` table already exists, created by `V1__create_tickets.sql`.

The `description` column is capped at 4000 bytes, so it cannot hold the 2000 Chinese characters the contract allows. Add a V2 migration that changes it to CLOB, without modifying V1. The backend enforces the length limit.

## Acceptance criteria

- [ ] `POST /api/tickets` returns 201, the full ticket and a `Location` header on success
- [ ] `priority` defaults to `MEDIUM` when omitted, and a new ticket has status `OPEN`
- [ ] Returns 400 when the title or description is empty, blank or too long, or when `priority` is invalid
- [ ] A description of 2000 Chinese characters or 2000 emoji can be created and reads back unchanged, with tests against a real Oracle database
- [ ] The V2 migration keeps the descriptions of existing tickets, and `description` is still NOT NULL
- [ ] `GET /api/tickets/{id}` returns the ticket, or 404 when it does not exist
- [ ] Error responses have type `application/problem+json`
- [ ] Every item above has a test, and `mvn verify` passes
- [ ] After `docker compose up --build`, a ticket can actually be created and fetched

## Implementation requirements

- [ ] Layers are controller → service → repository; the controller does not call the repository directly
- [ ] Use Lombok to reduce boilerplate, such as constructor injection and logging
- [ ] The repository uses Spring Data JDBC (for example, by extending `CrudRepository`) with no handwritten SQL; if SQL is really needed, explain why
- [ ] Comments, log messages, API messages, page text and test names in `backend/`, `db/` and `frontend/` are in English; Chinese is allowed only as test input data

## Out of scope

Listing, updating or deleting tickets, login, and new frontend pages or behavior changes.
