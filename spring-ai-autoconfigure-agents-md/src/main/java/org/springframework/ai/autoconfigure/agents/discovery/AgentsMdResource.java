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

import java.util.Objects;

import org.springframework.ai.autoconfigure.agents.parser.AgentsMdDocument;

/**
 * An applicable {@code AGENTS.md} document and its source location.
 *
 * @param location a display-safe source location
 * @param document the complete Markdown document
 * @author DaShaun Carter
 */
public record AgentsMdResource(String location, AgentsMdDocument document) {

	public AgentsMdResource {
		Objects.requireNonNull(location, "location must not be null");
		Objects.requireNonNull(document, "document must not be null");
	}

}
