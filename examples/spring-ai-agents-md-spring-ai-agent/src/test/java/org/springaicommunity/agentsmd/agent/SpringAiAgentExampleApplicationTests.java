/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springaicommunity.agentsmd.agent;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentRun;
import org.springframework.ai.agent.AgentRunResult;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.test.ScriptedChatModel;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdAdvisorParams;
import org.springframework.ai.autoconfigure.agents.discovery.AgentsMdResolver;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that the AGENTS.md advisor works inside Spring AI Agent runs.
 *
 * @author DaShaun Carter
 */
@SpringBootTest(properties = "spring.ai.model.chat=none")
@AutoConfigureMockMvc
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
class SpringAiAgentExampleApplicationTests {

	private static final String MARKER = "spring-ai-agents-md:start";

	private static final String REPOSITORY_ROOT_TEXT = "You are working on `spring-ai-agents-md`";

	private static final String EXAMPLE_RULE = "Each subagent works in its own workspace directory";

	private static final String SERVICE_RULE = "Begin every answer with the exact text `[service]`.";

	private static final String DOCS_RULE = "Begin every answer with the exact text `[docs]`.";

	private static final String REVIEW_RULE = "Begin every answer with the exact text `[review]`.";

	@Autowired
	private ScriptedChatModel chatModel;

	@Autowired
	private ChatClient.Builder chatClientBuilder;

	@Autowired
	@Qualifier("releaseAgent")
	private Agent<String, String> releaseAgent;

	@Autowired
	private AgentsMdResolver agentsMdResolver;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void releaseGraphScopesAgentsMdToEachSubagent() throws Exception {
		this.chatModel.reply("[service] code").reply("[docs] ## Changes");

		this.mockMvc
			.perform(post("/release").contentType(MediaType.APPLICATION_JSON)
				.content("{\"change\":\"Add a /health endpoint\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.notes").value("[docs] ## Changes"));

		assertScopedSystemMessages(this.chatModel.getPrompts());
	}

	@Test
	void streamingRunScopesAgentsMdToEachSubagent() throws Exception {
		this.chatModel.reply("[service] code").reply("[docs] ## Changes");

		try (AgentRun<String> run = this.releaseAgent.run("Add a /health endpoint")) {
			assertThat(run.output()).isEqualTo("[docs] ## Changes");
		}

		assertScopedSystemMessages(this.chatModel.getPrompts());
	}

	@Test
	void agentsMdIsSentEachToolRoundButNeverStoredInTheConversation() {
		this.chatModel.replyWithToolCall("buildStatus", "{}").reply("[service] the build is green");
		Agent<String, String> agent = ChatClientAgent
			.builder(this.chatClientBuilder.clone().defaultTools(new BuildTools()).build())
			.attribute(AgentsMdWorkspace.KEY, (context) -> Path.of("workspaces/service").toAbsolutePath())
			.build();

		AgentRunResult<String> result = agent.result("Is the build green?");

		assertThat(result.output()).isEqualTo("[service] the build is green");
		assertThat(this.chatModel.getPrompts()).hasSize(2)
			.allSatisfy((prompt) -> assertThat(systemText(prompt)).contains(SERVICE_RULE));
		List<Message> messages = result.messages();
		assertThat(messages).extracting((message) -> message.getClass().getSimpleName())
			.containsExactly(UserMessage.class.getSimpleName(), AssistantMessage.class.getSimpleName(),
					ToolResponseMessage.class.getSimpleName(), AssistantMessage.class.getSimpleName());
		assertThat(messages).noneSatisfy((message) -> assertThat(String.valueOf(message.getText())).contains(MARKER));
	}

	@Test
	void requestsOutsideARunFallBackToTheWorkingDirectoryOrExplicitTarget() {
		this.chatModel.reply("plain").reply("targeted");
		ChatClient client = this.chatClientBuilder.clone().build();

		client.prompt().user("hello").call().content();
		client.prompt()
			.user("hello")
			.advisors(AgentsMdAdvisorParams.target(Path.of("workspaces/docs").toAbsolutePath()))
			.call()
			.content();

		List<Prompt> prompts = this.chatModel.getPrompts();
		assertThat(systemText(prompts.get(0))).contains(EXAMPLE_RULE).doesNotContain(SERVICE_RULE, DOCS_RULE);
		assertThat(systemText(prompts.get(1))).contains(EXAMPLE_RULE, DOCS_RULE).doesNotContain(SERVICE_RULE);
	}

	@Test
	void modelGraphAgentSendsWorkspaceAgentsMdAsInstructions() throws Exception {
		this.chatModel.reply("[review] - no risks");

		this.mockMvc
			.perform(post("/review").contentType(MediaType.APPLICATION_JSON)
				.content("{\"change\":\"Add a /health endpoint\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.review").value("[review] - no risks"));

		String system = systemText(this.chatModel.lastPrompt());
		assertThat(system).contains(EXAMPLE_RULE, REVIEW_RULE)
			.doesNotContain(SERVICE_RULE, DOCS_RULE, REPOSITORY_ROOT_TEXT);
		// The advisor is not involved: the instructions carry the context once, without
		// its markers
		assertThat(system).doesNotContain(MARKER);
	}

	@Test
	void modelGraphAgentInstructionsAreSentEachToolRoundButNeverStoredInTheConversation() {
		this.chatModel.replyWithToolCall("buildStatus", "{}").reply("[review] - the build is green");
		Agent<String, String> agent = ReviewAgentConfiguration.instructedAgent(this.chatModel, this.agentsMdResolver,
				Path.of("workspaces/review").toAbsolutePath(), new BuildTools());

		AgentRunResult<String> result = agent.result("Is the build green?");

		assertThat(result.output()).isEqualTo("[review] - the build is green");
		assertThat(this.chatModel.getPrompts()).hasSize(2)
			.allSatisfy((prompt) -> assertThat(systemText(prompt)).contains(REVIEW_RULE));
		assertThat(result.messages()).extracting((message) -> message.getClass().getSimpleName())
			.containsExactly(UserMessage.class.getSimpleName(), AssistantMessage.class.getSimpleName(),
					ToolResponseMessage.class.getSimpleName(), AssistantMessage.class.getSimpleName());
	}

	private static void assertScopedSystemMessages(List<Prompt> prompts) {
		assertThat(prompts).hasSize(2);
		assertThat(systemText(prompts.get(0))).contains(EXAMPLE_RULE, SERVICE_RULE)
			.doesNotContain(DOCS_RULE, REPOSITORY_ROOT_TEXT);
		assertThat(systemText(prompts.get(1))).contains(EXAMPLE_RULE, DOCS_RULE).doesNotContain(SERVICE_RULE);
		// The document subagent sees the conversation of the implement subagent, without
		// its AGENTS.md
		assertThat(prompts.get(1).getInstructions()).filteredOn((message) -> !(message instanceof SystemMessage))
			.noneSatisfy((message) -> assertThat(String.valueOf(message.getText())).contains(MARKER));
	}

	private static String systemText(Prompt prompt) {
		return String.valueOf(prompt.getSystemMessage().getText());
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class ScriptedModelConfiguration {

		@Bean
		ScriptedChatModel chatModel() {
			return new ScriptedChatModel();
		}

	}

	static class BuildTools {

		@Tool(description = "Report the status of the build")
		String buildStatus() {
			return "green";
		}

	}

}
