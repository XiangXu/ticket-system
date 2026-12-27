# Ticket System

A project for practicing multi-agent collaboration: Angular 22, Spring Boot 4, Oracle 23ai, Docker.

## First run

```bash
mv setup/claude .claude && mv setup/github .github && rmdir setup
cp .env.example .env
git init -b main && git add . && git commit -m "chore: project skeleton"
docker compose up --build
```

The first line enables the agent configuration and CI. It contains a hook that runs automatically, so you may want to look through `setup/` before moving it.

The first run downloads the Oracle image and dependencies, so it takes a while. Then open http://localhost:4200. If the backend and database both show "Up", everything is working.

The repository needs at least one commit before agents can create worktrees.

## Have the agents do the first task

```bash
claude --agent orchestrator
```

Then enter: `Do docs/tasks/001-create-ticket.md`

Trust this directory when you first open it; otherwise the hook that restricts directories will not run.

## Roadmap

1. **V1**: backend + reviewer complete task 001
2. **V2**: all six agents build a "comments" feature together, with frontend and backend in parallel
3. **V3**: automatic ticket classification with AI, and similar ticket search (Spring AI + Oracle vector search)
4. **V4**: call the Claude API from Java and write a small orchestrator yourself

## Known limitations

The directory restrictions only cover the Edit and Write tools. Agents can still change other places with Bash commands, so the reviewer also checks for out-of-scope changes.
