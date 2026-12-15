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

package org.springframework.ai.autoconfigure.agents.parser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.Resource;
import org.springframework.util.Assert;

/**
 * Reads standard Markdown into an {@link AgentsMdDocument} without imposing a schema.
 *
 * @author DaShaun Carter
 */
public class AgentsMdReader {

	/**
	 * Read an {@code AGENTS.md} resource as UTF-8.
	 * @param resource source resource
	 * @return parsed document
	 * @throws IOException when the resource cannot be read
	 */
	public AgentsMdDocument read(Resource resource) throws IOException {
		Assert.notNull(resource, "Resource must not be null");
		try (InputStream inputStream = resource.getInputStream()) {
			return read(inputStream);
		}
	}

	/**
	 * Read an {@code AGENTS.md} input stream as UTF-8. The caller retains ownership of
	 * the stream.
	 * @param inputStream source stream
	 * @return parsed document
	 * @throws IOException when the stream cannot be read
	 */
	public AgentsMdDocument read(InputStream inputStream) throws IOException {
		Assert.notNull(inputStream, "InputStream must not be null");
		return read(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
	}

	/**
	 * Read {@code AGENTS.md} Markdown content.
	 * @param content markdown content
	 * @return parsed document
	 */
	public AgentsMdDocument read(String content) {
		Assert.notNull(content, "Content must not be null");
		return new AgentsMdDocument(content);
	}

}
