# 002 Cucumber tests with Testcontainers (backend)

**Assigned to:** backend, then reviewer. No other agents in this round.

Depends on 001. The branch starts from `feature/001-create-ticket`.

## What to do

Introduce Cucumber and Testcontainers in `backend/`, and move the existing tests to the rules in `docs/tasks/testing.md`. The operations covered are `createTicket`, `getTicket` and `getHealth`. Production behavior and the contract do not change.

## Acceptance criteria

- [ ] Scenarios run against the whole application over HTTP, with Oracle in Testcontainers and the schema created by the real Flyway scripts in `db/migration/`
- [ ] Creating a ticket: 201, full ticket, `Location` header that leads to the same ticket, `OPEN` status, default `MEDIUM` priority, and each allowed priority
- [ ] Descriptions of 2000 Chinese characters and of 2000 emoji are created and read back unchanged
- [ ] Every error in the contract for these operations has a scenario that checks the status and `application/problem+json`: empty, blank and too long title or description, invalid priority, and unknown ticket
- [ ] `getHealth` has a scenario for a working database; the 503 case may be a scenario or a unit test
- [ ] A test migrates a V1 schema with existing tickets to V2 and proves that the descriptions are kept and the column is still NOT NULL
- [ ] `TicketRepositoryOracleTest` and the `ORACLE_TEST` switch are gone, and their coverage is kept
- [ ] Remaining unit tests cover negative cases or state why they are needed; no existing coverage is lost
- [ ] `mvn verify` passes with 0 skipped, both in the CI setup and in a Maven container that uses the host's Docker

## Out of scope

Production code changes (report any bug instead), new endpoints, contract or migration changes, and frontend or browser tests.
