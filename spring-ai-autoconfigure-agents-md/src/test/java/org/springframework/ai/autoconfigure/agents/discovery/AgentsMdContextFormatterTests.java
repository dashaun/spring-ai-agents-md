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

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.ai.autoconfigure.agents.parser.AgentsMdDocument;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the context formatter.
 *
 * @author DaShaun Carter
 */
class AgentsMdContextFormatterTests {

	@Test
	void byteSizeMatchesSerializedContextForSingleDocument() {
		List<AgentsMdResource> resources = List
			.of(new AgentsMdResource("AGENTS.md", new AgentsMdDocument("# Root instructions")));

		assertThat(AgentsMdContextFormatter.byteSize(resources))
			.isEqualTo(new AgentsMdResolution(Path.of("."), resources).toSystemPromptContext()
				.getBytes(StandardCharsets.UTF_8).length);
	}

	@Test
	void byteSizeMatchesSerializedContextForMultipleDocuments() {
		List<AgentsMdResource> resources = List.of(new AgentsMdResource("AGENTS.md", new AgentsMdDocument("# Root")),
				new AgentsMdResource("module/AGENTS.md", new AgentsMdDocument("# Module")));

		assertThat(AgentsMdContextFormatter.byteSize(resources))
			.isEqualTo(new AgentsMdResolution(Path.of("."), resources).toSystemPromptContext()
				.getBytes(StandardCharsets.UTF_8).length);
	}

	@Test
	void byteSizeIsZeroForEmptyResources() {
		assertThat(AgentsMdContextFormatter.byteSize(List.of())).isZero();
	}

	@Test
	void formatMatchesExpectedEnvelope() {
		List<AgentsMdResource> resources = List.of(new AgentsMdResource("AGENTS.md", new AgentsMdDocument("# Root")),
				new AgentsMdResource("module/AGENTS.md", new AgentsMdDocument("# Module")));

		String context = AgentsMdContextFormatter.format(resources);

		assertThat(context).startsWith("# AGENTS.md instructions")
			.contains("When document instructions conflict, the closest document takes precedence.")
			.containsSubsequence("# Root", "# Module");
	}

}
