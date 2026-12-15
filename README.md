# Spring AI AGENTS.md

[![CI](https://github.com/dashaun/spring-ai-agents-md/actions/workflows/ci.yml/badge.svg)](https://github.com/dashaun/spring-ai-agents-md/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://adoptium.net/temurin/releases/?version=17)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.x%20%7C%204.2.x-6DB33F.svg)](https://docs.spring.io/spring-boot/)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.x-6DB33F.svg)](https://docs.spring.io/spring-ai/reference/)

Give the agents you build with Spring AI the same project instructions your coding agents
already follow. Teams write [`AGENTS.md`](https://agents.md) files so that coding agents
such as Goose, Claude Code, and Codex know how to build, test, and change their projects.
This Spring Boot starter reads those files and adds them to every Spring AI `ChatClient`
request, so the agents you write in Java follow the same rules. `AGENTS.md` is an open
format stewarded by the [Agentic AI Foundation (AAIF)](https://aaif.io/) under the Linux
Foundation.

## Quick Look

Add the repository and the starter:

```xml
<repositories>
    <repository>
        <id>spring-ai-agents-md</id>
        <url>https://us-central1-maven.pkg.dev/dashaun-dev/maven-public</url>
    </repository>
</repositories>

<dependency>
    <groupId>org.springaicommunity</groupId>
    <artifactId>spring-ai-starter-agents-md</artifactId>
    <version>0.1.0</version>
</dependency>
```

Build your `ChatClient` as usual. The starter attaches its advisor to Spring AI's
auto-configured builder, so there is nothing to register:

```java
@Bean
ChatClient chatClient(ChatClient.Builder builder) {
    return builder.build();
}
```

Each request now carries the applicable `AGENTS.md` files in its system message, composed
from the broadest directory down to the one closest to the request's target:

```java
chatClient.prompt()
    .advisors(AgentsMdAdvisorParams.target(Path.of("service/src/main/java/Example.java")))
    .user("Add a health endpoint")
    .call()
    .content();
```

> [!IMPORTANT]
> Releases are published to a public Google Cloud Artifact Registry repository that needs
> no credentials, until the project publishes to Maven Central. APIs may change before the
> first stable release.

## What You Get

- **Hierarchy that follows the format.** Nested `AGENTS.md` files compose from broadest to
  closest, the closest instructions win when they conflict, and sibling directories never
  apply.
- **Any model, any call style.** It works with every Spring AI model provider, for
  synchronous and streaming calls, and on every round of a tool loop.
- **Spring AI Agent support.** Each subagent of a
  [Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent) graph
  can follow the `AGENTS.md` files of its own workspace.
- **Live reload.** Edits to `AGENTS.md` apply to the next request, with optional caching
  for high-throughput applications.
- **Safety limits.** Depth, document-count, and size limits keep oversized files out of
  the prompt.
- **Observability that keeps content private.** Micrometer observations and metrics
  record what was applied, and document contents never reach logs, tags, or exceptions.
- **No schema.** Documents stay ordinary Markdown and pass through unchanged.

## See It Working

| Example | What it shows |
| :--- | :--- |
| [Repository steward](examples/spring-ai-agents-md-coding-agent) | An AGENTS.md-aware coding agent built with Spring AI and Spring Shell that proposes changes for you to review before anything is applied |
| [Spring AI Agent example](examples/spring-ai-agents-md-spring-ai-agent) | A `GraphAgent` whose subagents each follow their own workspace's `AGENTS.md`, and a `ModelGraphAgent` that receives it as agent instructions |
| [Ollama example](examples/spring-ai-agents-md-example) | A small web application with a `/chat` endpoint, Actuator metrics, and an opt-in test against a real model running in a Testcontainer |

[![Repository steward demo](https://img.youtube.com/vi/bIlYmp_iiBM/maxresdefault.jpg)](https://youtu.be/bIlYmp_iiBM)

In the [repository steward demo](https://youtu.be/bIlYmp_iiBM), which runs under a minute,
the steward discovers the `AGENTS.md` files that apply to a nested Java file, proposes a
patch, and applies it only after you approve it.

Each example has its own README with launch commands and test details. The story behind
the project, from precedence rules to the repository steward, is in
[Spring AI + AGENTS.md Repository Steward](https://dashaun.com/posts/spring-ai-meets-agents-md-repository-steward/).

## Specification Alignment

The [AGENTS.md format](https://agents.md) is standard Markdown:

- It has no required fields or headings.
- Authors may organize instructions with any headings that fit their project.
- Instructions can cover build steps, tests, code style, pull-request expectations, or
  any other information useful to an agent.
- In a repository hierarchy, the closest `AGENTS.md` to the file being changed takes
  precedence, while explicit user instructions override file-based instructions.

The library does not assign special meaning to heading names or rewrite the document into
a project-specific schema. Each complete Markdown document is preserved unchanged inside
a small framework-owned context envelope that declares user and hierarchical precedence.
The injected block is delimited by `<!-- spring-ai-agents-md:start -->` and
`<!-- spring-ai-agents-md:end -->` HTML comments so the advisor can replace it reliably
when the active target changes, even when other advisors append to the system message.

## Requirements

| Technology | Supported version |
| :--- | :--- |
| Java | 17 or later |
| Spring Boot | 4.1.x, 4.2.x |
| Spring AI | 2.x |

Spring Boot 3.x is not a supported target for this project.

The starter does not force a specific Spring Boot or Spring AI version onto your
application. Its published POM declares the lowest supported versions, Spring Boot 4.1.0
and Spring AI 2.0.0, and the auto-configuration module marks its framework dependencies
`optional`. The Spring Boot and Spring AI dependency management in your application
overrides those versions, so the versions you already manage win. CI builds and tests
every supported combination of Spring Boot and Spring AI before a change is merged.

## Getting Started

### Add the Dependency

Add the repository and the starter dependency shown in [Quick Look](#quick-look). The
starter brings in the focused `spring-ai-autoconfigure-agents-md` module and the Spring
dependencies needed to activate it. Gradle users add the same repository URL with
`maven { url = uri("https://us-central1-maven.pkg.dev/dashaun-dev/maven-public") }` and
depend on `org.springaicommunity:spring-ai-starter-agents-md:0.1.0`.

To try unreleased changes, build the snapshot from `main` with the included Maven Wrapper
and depend on the version in its `pom.xml`:

```shell
git clone https://github.com/dashaun/spring-ai-agents-md.git
cd spring-ai-agents-md
./mvnw clean install
```

### Add AGENTS.md

Place `AGENTS.md` at the repository root. No property is required. For nested projects,
add another `AGENTS.md` in the subproject. For a request that targets
`service/src/main/java/Example.java`, the starter applies:

```text
repository/
├── .git/
├── AGENTS.md                  ← applied first (broadest scope)
├── docs/
│   └── AGENTS.md              ← not applied (sibling directory)
└── service/
    ├── AGENTS.md              ← applied last (closest scope, wins on conflict)
    └── src/main/java/
        └── Example.java       ← request target
```

This hierarchical behavior follows the accumulation, directory jurisdiction, and
closest-scope precedence semantics described by the proposed
[AGENTS.md v1.1 clarification](https://github.com/agentsmd/agents.md/issues/135). The
clarification is currently a proposal rather than part of the adopted specification.
Discovery does not traverse above the repository boundary. When no repository boundary is
present, discovery is confined to the configured working directory.

Set `spring.ai.agents-md.boundary` to stop discovery at a directory of your choosing
instead of the repository root. This helps when an application lives inside a larger
repository whose higher-level `AGENTS.md` files are written for other agents, such as
contributors' coding agents. Targets outside the configured boundary receive no
filesystem documents and use the fallback.

If no filesystem document applies, the starter uses `classpath:AGENTS.md` as a fallback.

AGENTS.md accepts ordinary Markdown and does not require particular sections. For
example:

```markdown
# Sample AGENTS.md

## Dev environment tips

- Use Java 17 or later.
- Use the Maven Wrapper instead of a system Maven installation.

## Testing instructions

- Run `./mvnw clean test` before submitting changes.
- Add or update tests for changed behavior.

## PR instructions

- Keep pull requests focused.
- Sign every commit.
```

## Choosing the Target

Each advisor invocation resolves the documents for one target path. When the target is
known before a request, pass it with `AgentsMdAdvisorParams.target(..)`, as in
[Quick Look](#quick-look).

Filesystem tools can propagate the path they accessed, so later rounds of the tool loop
resolve the documents for that path:

```java
@Tool
String readFile(String path, ToolContext toolContext) {
    Path target = Path.of(path);
    AgentsMdAdvisorParams.propagateActivePath(toolContext, target);
    return Files.readString(target);
}
```

An explicit request target takes priority over a tool-propagated path. If neither is
present, the starter resolves from the JVM working directory.

Tool-propagated state belongs to the `ChatClient` built from that builder. The active
path is shared mutable state across every request on that `ChatClient`, designed for
sequential tool loops. Applications that issue concurrent requests for different
workspaces must pass an explicit target on each request instead. When the active path is
accessed from a different thread than the previous access, the starter logs a warning
once so the misuse is visible; the warning does not change resolution behavior.

For operations spanning unrelated subtrees, filesystem tools should propagate the path
for each operation, or the caller should issue separate requests with an explicit target
for each subtree. The starter does not merge instructions from unrelated target paths
into one request.

## Creating the Advisor Programmatically

Automatic attachment applies to Spring AI's auto-configured `ChatClient.Builder`. Clients
created directly with `ChatClient.builder(chatModel)` or `ChatClient.create(chatModel)`
bypass Spring Boot builder customizers and observability. To add the advisor yourself,
use the fluent builder or the single-document factory:

```java
AgentsMdSystemAdvisor advisor = AgentsMdSystemAdvisor.builder()
    .resolver(resolver)
    .targetPathResolver(targetPathResolver)
    .observationRegistry(observationRegistry)
    .order(AgentsMdSystemAdvisor.DEFAULT_ORDER) // optional
    .build();

AgentsMdSystemAdvisor single = AgentsMdSystemAdvisor.of(new AgentsMdDocument(markdown));
```

## Use with Spring AI Agent

[Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent) builds
agents, graphs, and subagents on top of Spring AI. Version 0.8.0 requires Spring AI 2.1
and Spring Boot 4.2.

A `ChatClientAgent` sends every model round through the `ChatClient` advisor chain,
including streaming runs and tool loops, so a client built from the auto-configured
`ChatClient.Builder` already applies `AGENTS.md`. To give each subagent its own workspace,
set a run attribute on the agent and register an `AgentsMdTargetPathResolver` that reads
it from the `ExecutionContext` Spring AI Agent places in the advisor context:

```java
static final AttributeKey<Path> WORKSPACE = AttributeKey.of("agentsMdWorkspace", Path.class);

@Bean
AgentsMdTargetPathResolver agentsMdTargetPathResolver() {
    AgentsMdTargetPathResolver fallback =
        new DefaultAgentsMdTargetPathResolver(Path.of(System.getProperty("user.dir")));
    return (request) -> {
        ExecutionContext context = ExecutionContext.from(request.context());
        Path workspace = (context != null) ? context.getAttribute(WORKSPACE) : null;
        return (workspace != null) ? workspace : fallback.resolve(request);
    };
}

Agent<String, String> implementer = ChatClientAgent.builder(chatClientBuilder.clone().build())
    .attribute(WORKSPACE, (context) -> Path.of("workspaces/service"))
    .build();
```

A `ModelGraphAgent` calls its `ChatModel` without a `ChatClient`, so the advisor does not
apply. Pass the resolved documents as the agent's instructions instead. They are fixed
when the agent is built, so edits to the files apply after a restart, and
`instructions(..)` rejects empty text, so skip it when no document applies:

```java
String instructions = agentsMdResolver.resolve(Path.of("workspaces/review"))
    .toSystemPromptContext();
Agent<String, String> reviewer = ModelGraphAgent.builder(ToolCallLoop.create(), chatModel)
    .instructions(instructions)
    .build();
```

The [Spring AI Agent example](examples/spring-ai-agents-md-spring-ai-agent) shows both
approaches with tests, including a resolver that also honors an explicit request target.

## Configuration

| Property | Default | Description |
| :--- | :--- | :--- |
| `spring.ai.agents-md.enabled` | `true` | Enables AGENTS.md auto-configuration. |
| `spring.ai.agents-md.location` | unset | Explicit Spring resource that replaces target-aware discovery completely. |
| `spring.ai.agents-md.fallback-location` | `classpath:AGENTS.md` | Fallback consulted only when no filesystem document applies. |
| `spring.ai.agents-md.inject-into-system-prompt` | `true` | Creates and automatically attaches the `AgentsMdSystemAdvisor`. |
| `spring.ai.agents-md.max-depth` | `32` | Maximum number of directories inspected from the active target toward its boundary. |
| `spring.ai.agents-md.max-documents` | `16` | Maximum number of documents composed for one target. |
| `spring.ai.agents-md.max-document-size` | `64KB` | Maximum UTF-8 byte size of one document. |
| `spring.ai.agents-md.max-total-size` | `256KB` | Maximum UTF-8 byte size of the composed prompt context, including hierarchy headings. |
| `spring.ai.agents-md.cache-ttl` | `0` | TTL for cached resolution results; `0` disables caching and keeps live reload. |
| `spring.ai.agents-md.boundary` | unset | Directory where discovery stops, in place of the nearest `.git` directory. Relative paths resolve against the working directory. |

If neither an applicable filesystem document nor the fallback resource exists, prompt
augmentation is a no-op.

Setting `spring.ai.agents-md.location` disables filesystem traversal and classpath
fallback selection. The configured resource must exist and be readable.

Safety limits apply to filesystem documents, the classpath fallback, and an explicitly
configured location. Oversized documents are skipped whole rather than truncated. Once
the aggregate or document-count limit is reached, composition stops while preserving the
broadest-to-closest order of accepted documents. Invalid non-positive limits fail during
configuration binding.

## Live Reload

By default, resolution happens for every Advisor invocation without caching document
content. Changes to filesystem `AGENTS.md` files therefore apply to the next request or
tool-loop pass; no application restart or file watcher is required. When a filesystem
tool propagates a new active path, the advisor replaces its previously injected context
with the newly applicable documents.

For high-throughput deployments, set `spring.ai.agents-md.cache-ttl` to a positive
duration (for example `5s`) to cache each resolved target for that period. Caching trades
live-reload immediacy for reduced filesystem I/O: changes to `AGENTS.md` files are picked
up only after the TTL expires. The cache is bounded and thread-safe; a zero TTL (the
default) disables it entirely.

## Logging and Observability

The library uses SLF4J and Spring Boot's standard logging configuration. Document loading
is logged at DEBUG under:

```text
org.springframework.ai.autoconfigure.agents
```

Debug messages include only the selected resource location and character count. The
contents of `AGENTS.md` are never written to logs.

When an `ObservationRegistry` is available, the advisor emits this Micrometer
observation around prompt augmentation:

| Observation | Low-cardinality key | Values |
| :--- | :--- | :--- |
| `spring.ai.agents.md.advisor` | `spring.ai.agents.md.document.state` | `present`, `empty` |
| `spring.ai.agents.md.advisor` | `spring.ai.agents.md.document.count` | `zero`, `one`, `multiple` |
| `spring.ai.agents.md.advisor` | `spring.ai.agents.md.resolution.outcome` | `complete`, `depth-limit`, `document-limit`, `size-limit` |

When a `MeterRegistry` is available, the
`spring.ai.agents.md.context.size` distribution summary records the number of characters
added to the system prompt. It exposes aggregate count, total, and maximum values without
using context size or resource paths as tags.

When a safety limit is reached, the advisor also publishes one
`AgentsMdLimitReachedEvent` for that resolution. Interactive applications can listen for
the event and render an immediate warning without coupling the starter to a particular
terminal or user interface:

```java
@EventListener
void warnAboutAgentsMdLimit(AgentsMdLimitReachedEvent event) {
    System.err.printf(
        "AGENTS.md %s reached for %s; %d documents were applied.%n",
        event.outcome(), event.target(), event.acceptedDocumentCount());
}
```

The event contains the normalized target, resolution outcome, accepted document count,
injected UTF-8 context size, and configured limit. It never contains document contents.
Spring application events are synchronous by default, so listeners should return quickly
and must not throw exceptions. CLI listeners can rate-limit repeated notifications from
tool loops if needed.

The contextual name is `agents-md advisor`. The observation covers only the local prompt
augmentation step; it does not wrap the downstream model call or duplicate Spring AI's
model observations. No document contents or resource paths are added as observation
tags. If no registry is configured, instrumentation uses Micrometer's no-op registry.

## API at a Glance

For applications that use the library directly instead of through auto-configuration:

| Type | Purpose |
| :--- | :--- |
| `AgentsMdReader` | Reads an `AGENTS.md` from a `String`, `InputStream`, or Spring `Resource` as UTF-8, preserving headings, prose, lists, tables, code blocks, whitespace, and line endings |
| `AgentsMdDocument` | Immutable record holding the complete document |
| `AgentsMdResolver` | Resolves the applicable documents for a target path; `FilesystemAgentsMdResolver` is the auto-configured implementation |
| `AgentsMdTargetPathResolver` | Decides the target path for a `ChatClient` request |
| `AgentsMdSystemAdvisor` | Adds the resolved documents to the system message, built with `builder()` or `of(..)` |
| `AgentsMdAdvisorParams` | Request parameters for an explicit target and tool-propagated paths |

The public API uses JSpecify nullness annotations with non-null defaults, and Jackson 3
through Spring Boot 4 dependency management.

## Contributing

Contributions are welcome. [CONTRIBUTING.md](CONTRIBUTING.md) covers the project
structure, build commands, formatting and coverage rules, and how to submit a pull
request. Follow the Spring AI Community
[Code of Conduct](https://github.com/spring-ai-community/.github/blob/main/CODE_OF_CONDUCT.md).

## Security

Report suspected vulnerabilities privately as described in [SECURITY.md](SECURITY.md).
Do not disclose security issues in a public GitHub issue.

## License

Spring AI AGENTS.md is available under the [Apache License 2.0](LICENSE).

## Links

- [AGENTS.md](https://agents.md)
- [Agentic AI Foundation](https://aaif.io/)
- [Spring AI documentation](https://docs.spring.io/spring-ai/reference/)
- [Spring Boot documentation](https://docs.spring.io/spring-boot/)
- [Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent)
- [Spring AI Community](https://github.com/spring-ai-community)
- [Spring AI + AGENTS.md Repository Steward](https://dashaun.com/posts/spring-ai-meets-agents-md-repository-steward/)
- [Issue tracker](https://github.com/dashaun/spring-ai-agents-md/issues)
