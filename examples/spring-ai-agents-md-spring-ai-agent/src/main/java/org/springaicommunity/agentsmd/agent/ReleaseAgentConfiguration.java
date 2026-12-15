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

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdTargetPathResolver;
import org.springframework.ai.autoconfigure.agents.advisor.DefaultAgentsMdTargetPathResolver;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.graph.Graph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * A release graph of two {@link ChatClientAgent} subagents, each working in its own
 * workspace and therefore following its own AGENTS.md files.
 *
 * <p>
 * The {@link ChatClient.Builder} is the one auto-configured by Spring AI, so every client
 * already carries the AGENTS.md advisor. No memory advisor is added: the conversation of
 * the run carries the history.
 *
 * @author DaShaun Carter
 */
@Configuration(proxyBeanMethods = false)
class ReleaseAgentConfiguration {

	@Bean
	AgentsMdTargetPathResolver agentsMdTargetPathResolver() {
		return new RunWorkspaceTargetPathResolver(
				new DefaultAgentsMdTargetPathResolver(Path.of(System.getProperty("user.dir"))));
	}

	@Bean
	Agent<String, String> releaseAgent(ChatClient.Builder builder,
			@Value("${agents-md.example.workspaces:workspaces}") Path workspaces) {
		Path root = workspaces.toAbsolutePath().normalize();
		Agent<String, String> implementer = workspaceAgent(builder, root.resolve("service"));
		Agent<String, String> documenter = workspaceAgent(builder, root.resolve("docs"));
		Graph<String, String> graph = Graph.sequence(AgentNodes.subAgent("implement", implementer))
			.transform((implementation) -> "Write the release notes for this implementation:\n\n" + implementation)
			.then(AgentNodes.subAgent("document", documenter))
			.build();
		return GraphAgent.builder(graph).build();
	}

	static Agent<String, String> workspaceAgent(ChatClient.Builder builder, Path workspace) {
		return ChatClientAgent.builder(builder.clone().build())
			.attribute(AgentsMdWorkspace.KEY, (context) -> workspace)
			.build();
	}

}
