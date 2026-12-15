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

import org.springframework.ai.agent.ExecutionContext;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdAdvisorParams;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdTargetPathResolver;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.util.Assert;

/**
 * Resolves the AGENTS.md target from the {@link AgentsMdWorkspace} attribute of the
 * Spring AI Agent run that sent the request.
 *
 * <p>
 * Precedence: an explicit {@link AgentsMdAdvisorParams#TARGET_PATH} advisor parameter,
 * then the workspace of the run, then the delegate (the active path recorded by tools, or
 * the working directory).
 *
 * @author DaShaun Carter
 */
public class RunWorkspaceTargetPathResolver implements AgentsMdTargetPathResolver {

	private final AgentsMdTargetPathResolver delegate;

	public RunWorkspaceTargetPathResolver(AgentsMdTargetPathResolver delegate) {
		Assert.notNull(delegate, "Delegate must not be null");
		this.delegate = delegate;
	}

	@Override
	public Path resolve(ChatClientRequest request) {
		if (!request.context().containsKey(AgentsMdAdvisorParams.TARGET_PATH)) {
			ExecutionContext context = ExecutionContext.from(request.context());
			Path workspace = (context != null) ? context.getAttribute(AgentsMdWorkspace.KEY) : null;
			if (workspace != null) {
				return workspace;
			}
		}
		return this.delegate.resolve(request);
	}

}
