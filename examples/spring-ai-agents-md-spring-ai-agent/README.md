# Spring AI AGENTS.md with Spring AI Agent

This example runs the AGENTS.md starter inside
[Spring AI Agent](https://github.com/spring-projects-experimental/spring-ai-agent)
0.8.0, the incubating agentic layer for Spring AI.

It shows both ways a Spring AI Agent can receive AGENTS.md instructions:

| Agent | Endpoint | How AGENTS.md reaches the model |
| --- | --- | --- |
| `GraphAgent` of two `ChatClientAgent` subagents | `POST /release` | The starter's advisor, resolved on every request for the workspace of the run |
| `ModelGraphAgent` | `POST /review` | The agent's instructions, resolved once when the agent is built |

Each agent works in its own workspace directory and follows the AGENTS.md files that
apply to it:

```text
spring-ai-agents-md-spring-ai-agent/
├── AGENTS.md                  # shared by every agent
└── workspaces/
    ├── service/AGENTS.md      # rules for the "implement" subagent
    ├── docs/AGENTS.md         # rules for the "document" subagent
    └── review/AGENTS.md       # rules for the review agent
```

For `POST /release`, the graph runs: `implement` describes the change in the service
workspace, a transform frames its answer as a release-notes request, and `document`
writes the notes in the docs workspace.

## ChatClientAgent: AGENTS.md through the advisor

`ChatClientAgent` sends every model round through the `ChatClient` advisor chain, so the
`AgentsMdSystemAdvisor` that the starter attaches to Spring AI's auto-configured
`ChatClient.Builder` applies with no extra wiring. That covers synchronous runs
(`result(..)`), asynchronous runs with model streaming (`run(..)`), and each round of the
client's tool loop.

For the graph, the example adds `RunWorkspaceTargetPathResolver`. Spring AI Agent puts
the `ExecutionContext` of the run into the advisor context, so the resolver reads an
`AgentsMdWorkspace.KEY` attribute from the run to decide which directory's AGENTS.md
files apply:

```java
ChatClientAgent.builder(builder.clone().build())
	.attribute(AgentsMdWorkspace.KEY, (context) -> workspace)
	.build();
```

Attributes are inherited by nested contexts and can be overridden by an
`ExecutionContextPropagation`, so each subagent of a graph can target its own directory.
An explicit `AgentsMdAdvisorParams.target(..)` on a request still takes precedence, and
requests made outside a run fall back to the starter's default resolution.

The injected block lives only in the system message sent to the model. Spring AI Agent
keeps instructions out of the run's conversation, so AGENTS.md content is not copied
into the history that subagents inherit or that a `SessionFeature` would persist.

## ModelGraphAgent: AGENTS.md as agent instructions

A `ModelGraphAgent` calls its `ChatModel` directly, without a `ChatClient`, so the
advisor never sees its requests. Spring AI Agent treats instructions as part of the
agent: they are sent as the system message of every model call, tool rounds included,
and are never stored in the conversation. `ReviewAgentConfiguration` therefore composes
the workspace's AGENTS.md files with the starter's `AgentsMdResolver` and passes them to
`instructions(..)`:

```java
String instructions = resolver.resolve(workspace).toSystemPromptContext();
ModelGraphAgent.builder(ToolCallLoop.create(), chatModel).instructions(instructions).build();
```

The instructions are a fixed string, so edits to the AGENTS.md files apply after a
restart, and the advisor's observations and metrics do not cover this agent. Use the
`ChatClientAgent` approach when you need per-run workspaces or live reload.

## Versions

Spring AI Agent 0.8.0 is built against Spring AI 2.1.0 and Spring Boot 4.2.0, so this
module imports those BOMs itself, under the `spring-ai-agent.spring-ai.version` and
`spring-ai-agent.spring-boot.version` properties. The CI matrix overrides
`spring-ai.version` and `spring-boot.version` for the rest of the build, and leaves this
module on the versions Spring AI Agent supports. The tests therefore also confirm that
the starter, built against each matrix version, runs on Spring AI 2.1.

## Run the tests

The tests use Spring AI Agent's `ScriptedChatModel`, so they need no model or Docker:

```shell
./mvnw -pl examples/spring-ai-agents-md-spring-ai-agent -am test
```

They verify that:

- each subagent of the graph receives its own workspace rules and not the other's,
  for both synchronous and streaming runs,
- the `ModelGraphAgent` sends its workspace rules as instructions on every tool round,
  without the advisor's markers, and keeps them out of the conversation,
- the AGENTS.md block is sent on every tool round and never stored in the conversation,
- requests outside a run use the working directory or an explicit target.
- the repository-root `AGENTS.md` never reaches the agents, because of the boundary.

## Run against Ollama

Install the reactor snapshot first:

```shell
./mvnw install -DskipTests
```

Then start the application with a model you have pulled. Thinking models need
`spring.ai.ollama.chat.think=false`, or their tokens go to reasoning and the answer
comes back empty:

```shell
./mvnw -pl examples/spring-ai-agents-md-spring-ai-agent spring-boot:run \
  -Dspring-boot.run.arguments="--spring.ai.ollama.chat.model=qwen3.6:35b-mlx --spring.ai.ollama.chat.num-predict=2000 --spring.ai.ollama.chat.think=false"
```

```shell
curl -s localhost:8080/release -H 'Content-Type: application/json' \
  -d '{"change":"Add a GET /health endpoint that returns {\"status\":\"UP\"}"}'
```

```shell
curl -s localhost:8080/review -H 'Content-Type: application/json' \
  -d '{"change":"Replace the in-memory session store with Redis and drop the 30 minute TTL"}'
```

## Discovery boundary

Discovery normally walks up to the git root, which would compose this repository's root
`AGENTS.md`, written for contributors to the library, into every prompt. Its opening line
tells the model it is working on the library, and real models followed it instead of
their workspace rules. The example sets

```properties
spring.ai.agents-md.boundary=.
```

so discovery stops at this module. The path is relative to the working directory, which
is the module directory when you use the Maven commands above.
