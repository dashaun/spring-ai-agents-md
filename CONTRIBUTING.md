# Contributing to Spring AI AGENTS.md

Thank you for contributing to the Spring AI Community. Contributions are governed by
the organization-wide [Code of Conduct](https://github.com/spring-ai-community/.github/blob/main/CODE_OF_CONDUCT.md).

## Before You Start

- Search existing issues and pull requests before opening a new one.
- Use an issue to discuss significant features or public API changes before investing
  in an implementation.
- Do not use public issues for security vulnerabilities. Follow [SECURITY.md](SECURITY.md)
  instead.

## Development

This project requires Java 17 or newer and uses the Maven Wrapper.

### Project Structure

```text
spring-ai-agents-md/
├── examples/
│   ├── spring-ai-agents-md-example/          # Runnable Ollama web application
│   ├── spring-ai-agents-md-coding-agent/     # Spring Shell repository steward
│   └── spring-ai-agents-md-spring-ai-agent/  # Spring AI Agent graph with per-agent AGENTS.md
├── spring-ai-autoconfigure-agents-md/  # Auto-configuration, public API, and tests
├── spring-ai-starter-agents-md/        # Dependency-only starter for applications
└── pom.xml                             # Parent and reactor build
```

### Commands

Run these from the repository root:

| Task | Command |
| :--- | :--- |
| Compile | `./mvnw clean compile` |
| Run all tests | `./mvnw clean test` |
| Run document reader tests | `./mvnw -pl spring-ai-autoconfigure-agents-md test -Dtest=AgentsMdReaderTests` |
| Apply formatting | `./mvnw spring-javaformat:apply` |
| Analyze dependencies | `./mvnw dependency:analyze` |

Spring Java Format and Checkstyle validation run during Maven's `validate` phase. JaCoCo
runs during `verify` and requires at least 85% line coverage independently for the
reader, advisor, and discovery packages.

### Spring Boot and Spring AI Versions

The build uses the lowest supported versions by default. Override them to test another
supported combination, as the CI matrix does:

| Property | Default | Override |
| :--- | :--- | :--- |
| `spring-boot.version` | `4.1.0` | `./mvnw clean test -Dspring-boot.version=4.2.0` |
| `spring-ai.version` | `2.0.0` | `./mvnw clean test -Dspring-ai.version=2.1.0` |

The Spring AI Agent example needs Spring AI 2.1 and Spring Boot 4.2, so it imports those
versions under its own properties and is not affected by these overrides. CI runs only for
pull requests that target `main`.

### Before Submitting

Apply the project formatter and run the complete test suite:

```bash
./mvnw spring-javaformat:apply
./mvnw clean test
```

Keep changes focused, add tests for changed behavior, and update documentation when a
change affects users.

## Commits and Pull Requests

- Sign every commit with a verified signature.
- Use concise, imperative commit subjects.
- Keep history linear; rebase instead of adding merge commits.
- Submit changes through a pull request. Direct changes to `main` are not accepted.
- Ensure all required status checks pass.
- Confirm that your contribution is compatible with the Apache License 2.0.

By submitting a contribution, you agree that it may be distributed under this project's
[Apache License 2.0](LICENSE).
