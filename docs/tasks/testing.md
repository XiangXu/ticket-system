# Testing rules

These rules apply to every backend task. Implementers and reviewers both check them.

- **Cucumber first.** Cover behavior with Cucumber scenarios that call the real HTTP API of the running application. Every acceptance criterion about API behavior has at least one scenario.
- **Unit tests only where needed.** Use them for negative cases, such as thrown exceptions, failures that are hard to trigger through the API, and large sets of invalid input. Any other unit test needs a short comment explaining why a scenario is not enough.
- **No duplicates.** Do not repeat in a unit test what a scenario already proves.
- **Testcontainers for external components.** Databases and any later external service run in Testcontainers. Do not mock them in scenarios, use an in-memory substitute, or depend on the Docker Compose services.
- **Never skipped silently.** `mvn verify` runs everything and needs only Docker. Tests are not switched on by an environment variable, and the build fails if Docker is unavailable.
- **Independent scenarios.** Each scenario creates its own data and passes in any order.
- **English, in business terms.** Feature files describe behavior, not implementation. Other languages appear only as test data.

## Review checklist

Missing scenarios for an acceptance criterion, skipped tests, and mocked external components in scenarios are blocking issues. A unit test that duplicates a scenario, or has no stated reason, is a suggestion.
