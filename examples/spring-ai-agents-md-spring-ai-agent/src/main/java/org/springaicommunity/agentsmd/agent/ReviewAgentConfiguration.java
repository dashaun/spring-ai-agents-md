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

import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.ModelGraphAgentBuilder;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.autoconfigure.agents.discovery.AgentsMdResolver;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * A {@link ModelGraphAgent} whose instructions are the AGENTS.md files of its workspace.
 *
 * <p>
 * A {@code ModelGraphAgent} calls its {@link ChatModel} directly, without a
 * {@code ChatClient}, so the AGENTS.md advisor does not apply to it. Spring AI Agent
 * treats instructions as part of the agent: they are sent as the system message of every
 * model call, tool rounds included, and are never stored in the conversation. The
 * starter's {@link AgentsMdResolver} composes the applicable files into those
 * instructions once, when the agent is built, so edits to the files apply after a
 * restart.
 *
 * @author DaShaun Carter
 */
@Configuration(proxyBeanMethods = false)
class ReviewAgentConfiguration {

	@Bean
	ModelGraphAgent<String, String> reviewAgent(ChatModel chatModel, AgentsMdResolver resolver,
			@Value("${agents-md.example.workspaces:workspaces}") Path workspaces) {
		return instructedAgent(chatModel, resolver, workspaces.toAbsolutePath().normalize().resolve("review"));
	}

	static ModelGraphAgent<String, String> instructedAgent(ChatModel chatModel, AgentsMdResolver resolver,
			Path workspace, Object... tools) {
		ModelGraphAgentBuilder<String, String> builder = ModelGraphAgent.builder(ToolCallLoop.create(), chatModel)
			.tools(tools);
		String instructions = resolver.resolve(workspace).toSystemPromptContext();
		if (!instructions.isBlank()) {
			builder.instructions(instructions);
		}
		return builder.build();
	}

}
