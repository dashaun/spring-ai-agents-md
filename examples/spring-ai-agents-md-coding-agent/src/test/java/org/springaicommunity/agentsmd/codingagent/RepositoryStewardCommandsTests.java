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

package org.springaicommunity.agentsmd.codingagent;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@SpringBootTest(args = "help", properties = "spring.shell.interactive.enabled=false")
/**
 * Tests for the repository steward shell commands.
 * @author DaShaun Carter
 */
class RepositoryStewardCommandsTests {

	@Autowired
	private RepositoryStewardCommands commands;

	@Autowired
	private ToolCallbackProvider toolCallbacks;

	@MockitoBean
	private ChatModel chatModel;

	@Test
	void asksAnAgentsMdAwareChatClient() {
		given(this.chatModel.getOptions()).willReturn(ChatOptions.builder().build());
		given(this.chatModel.call(any(Prompt.class)))
			.willReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Ready to steward.")))));

		assertThat(this.commands.steward("What instructions apply?")).isEqualTo("Ready to steward.");

		var prompt = org.mockito.ArgumentCaptor.forClass(Prompt.class);
		verify(this.chatModel).call(prompt.capture());
		assertThat(prompt.getValue().getSystemMessage().getText()).contains("You are a repository steward.")
			.contains("File changes are proposals until the user explicitly runs `apply-change`");
		assertThat(this.toolCallbacks.getToolCallbacks()).extracting((callback) -> callback.getToolDefinition().name())
			.containsExactlyInAnyOrder("listFiles", "readFile", "searchFiles", "proposePatch");
	}

	@Test
	void rejectsFabricatedProposalIdsWhenNoToolCreatedAProposal() {
		given(this.chatModel.getOptions()).willReturn(ChatOptions.builder().build());
		given(this.chatModel.call(any(Prompt.class)))
			.willReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Created fake-id.")))));

		assertThat(this.commands.steward("Propose a README change"))
			.contains("No proposal was created", "no proposal ID is valid")
			.doesNotContain("fake-id");
	}

}
