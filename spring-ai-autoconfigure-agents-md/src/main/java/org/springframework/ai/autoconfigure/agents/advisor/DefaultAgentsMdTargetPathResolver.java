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

package org.springframework.ai.autoconfigure.agents.advisor;

import java.nio.file.Path;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.util.Assert;

/**
 * Resolves explicit, tool-propagated, and working-directory targets in that order.
 *
 * @author DaShaun Carter
 */
public class DefaultAgentsMdTargetPathResolver implements AgentsMdTargetPathResolver {

	private final Path workingDirectory;

	public DefaultAgentsMdTargetPathResolver(Path workingDirectory) {
		Assert.notNull(workingDirectory, "Working directory must not be null");
		this.workingDirectory = workingDirectory.toAbsolutePath().normalize();
	}

	@Override
	public Path resolve(ChatClientRequest request) {
		Assert.notNull(request, "ChatClientRequest must not be null");
		Object explicitTarget = request.context().get(AgentsMdAdvisorParams.TARGET_PATH);
		if (explicitTarget != null) {
			return toPath(explicitTarget);
		}
		Object activePath = request.context().get(AgentsMdAdvisorParams.ACTIVE_PATH);
		if (activePath instanceof AgentsMdActivePath state) {
			return state.get().orElse(this.workingDirectory);
		}
		return this.workingDirectory;
	}

	private Path toPath(Object value) {
		if (value instanceof Path path) {
			return path;
		}
		if (value instanceof String path) {
			return Path.of(path);
		}
		throw new IllegalArgumentException(AgentsMdAdvisorParams.TARGET_PATH + " must be a Path or String");
	}

}
