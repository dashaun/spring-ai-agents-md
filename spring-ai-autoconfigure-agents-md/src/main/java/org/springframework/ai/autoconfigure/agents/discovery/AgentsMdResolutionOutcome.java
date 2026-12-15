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

/**
 * Outcome of resolving applicable AGENTS.md documents.
 *
 * @author DaShaun Carter
 */
public enum AgentsMdResolutionOutcome {

	/** Resolution completed without reaching a configured limit. */
	COMPLETE("complete"),

	/** Directory traversal reached the configured depth limit. */
	DEPTH_LIMIT("depth-limit"),

	/** The number of applicable documents reached the configured limit. */
	DOCUMENT_LIMIT("document-limit"),

	/** An individual or aggregate document size reached a configured limit. */
	SIZE_LIMIT("size-limit");

	private final String tagValue;

	AgentsMdResolutionOutcome(String tagValue) {
		this.tagValue = tagValue;
	}

	public String tagValue() {
		return this.tagValue;
	}

}
