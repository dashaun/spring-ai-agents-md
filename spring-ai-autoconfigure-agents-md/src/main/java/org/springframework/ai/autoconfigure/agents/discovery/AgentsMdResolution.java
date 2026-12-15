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

package org.springframework.ai.autoconfigure.agents.discovery;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * The {@code AGENTS.md} resources applicable to a target path, ordered from broadest
 * scope to closest scope.
 *
 * @param target normalized absolute target path
 * @param resources applicable resources, broadest first and closest last
 * @param outcome resolution outcome, including whether a safety limit was reached
 * @param configuredLimit configured value of the reached limit, or zero for a complete
 * resolution
 * @author DaShaun Carter
 */
public record AgentsMdResolution(Path target, List<AgentsMdResource> resources, AgentsMdResolutionOutcome outcome,
		long configuredLimit) {

	public AgentsMdResolution(Path target, List<AgentsMdResource> resources) {
		this(target, resources, AgentsMdResolutionOutcome.COMPLETE, 0);
	}

	public AgentsMdResolution(Path target, List<AgentsMdResource> resources, AgentsMdResolutionOutcome outcome) {
		this(target, resources, outcome, 0);
	}

	public AgentsMdResolution {
		Objects.requireNonNull(target, "target must not be null");
		resources = List.copyOf(Objects.requireNonNull(resources, "resources must not be null"));
		Objects.requireNonNull(outcome, "outcome must not be null");
		if (configuredLimit < 0) {
			throw new IllegalArgumentException("configuredLimit must not be negative");
		}
	}

	/**
	 * Format all applicable documents as system-prompt context. Documents retain their
	 * complete content inside an envelope that declares user and hierarchical precedence.
	 * @return system-prompt context, or an empty string when nothing applies
	 */
	public String toSystemPromptContext() {
		return AgentsMdContextFormatter.format(this.resources);
	}

}
