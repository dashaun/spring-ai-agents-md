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

package org.springaicommunity.agentsmd.example;

import org.junit.jupiter.api.Test;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the example's Ollama settings in {@code application.properties}. Spring AI
 * ignores unknown {@code spring.ai.ollama.chat.*} keys, so a renamed property silently
 * removes the token limit and lets a small model generate until the request times out.
 *
 * @author DaShaun Carter
 */
@SpringBootTest
class OllamaChatPropertiesTests {

	@Autowired
	private OllamaChatModel chatModel;

	@Test
	void appliesModelAndTokenLimitFromApplicationProperties() {
		assertThat(this.chatModel.getOptions().getModel()).isEqualTo(OllamaContainerConfiguration.MODEL);
		assertThat(this.chatModel.getOptions().getNumPredict()).isEqualTo(20);
	}

}
