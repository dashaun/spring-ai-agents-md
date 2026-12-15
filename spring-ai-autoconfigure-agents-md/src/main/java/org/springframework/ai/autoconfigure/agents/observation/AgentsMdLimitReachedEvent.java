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

package org.springframework.ai.autoconfigure.agents.observation;

import java.nio.file.Path;
import java.util.Objects;

import org.springframework.ai.autoconfigure.agents.discovery.AgentsMdResolutionOutcome;

/**
 * Published once when an advisor resolution reaches an AGENTS.md safety limit.
 *
 * @param target normalized active target
 * @param outcome limit that was reached
 * @param acceptedDocumentCount number of documents retained in the context
 * @param contextSizeBytes UTF-8 size of the context added to the prompt
 * @param configuredLimit configured value of the limit that was reached
 * @author DaShaun Carter
 */
public record AgentsMdLimitReachedEvent(Path target, AgentsMdResolutionOutcome outcome, int acceptedDocumentCount,
		long contextSizeBytes, long configuredLimit) {

	public AgentsMdLimitReachedEvent {
		Objects.requireNonNull(target, "target must not be null");
		Objects.requireNonNull(outcome, "outcome must not be null");
		if (outcome == AgentsMdResolutionOutcome.COMPLETE) {
			throw new IllegalArgumentException("outcome must describe a reached limit");
		}
		if (acceptedDocumentCount < 0 || contextSizeBytes < 0 || configuredLimit < 1) {
			throw new IllegalArgumentException("counts, sizes, and limits must not be negative or zero");
		}
	}

}
