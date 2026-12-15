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

import org.springframework.ai.agent.AttributeKey;

/**
 * Run attribute naming the directory whose AGENTS.md files apply to an agent.
 *
 * <p>
 * Set it with {@code attribute(AgentsMdWorkspace.KEY, context -> path)} on an agent
 * builder. Attributes are inherited by nested contexts and can be overridden by a
 * propagation, so each subagent of a graph can work in its own directory.
 *
 * @author DaShaun Carter
 */
public final class AgentsMdWorkspace {

	/**
	 * The workspace attribute key.
	 */
	public static final AttributeKey<Path> KEY = AttributeKey.of("agentsMdWorkspace", Path.class);

	private AgentsMdWorkspace() {
	}

}
