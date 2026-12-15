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

/**
 * Resolve the {@code AGENTS.md} instructions applicable to a target path.
 *
 * @author DaShaun Carter
 */
@FunctionalInterface
public interface AgentsMdResolver {

	/**
	 * Resolve instructions for a file or directory.
	 * @param target target file or directory
	 * @return applicable instructions
	 */
	AgentsMdResolution resolve(Path target);

}
