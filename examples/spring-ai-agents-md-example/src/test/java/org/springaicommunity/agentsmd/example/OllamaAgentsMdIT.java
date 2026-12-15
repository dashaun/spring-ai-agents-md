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

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.ollama.OllamaContainer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test against a real Ollama model. The response is capped by
 * {@code spring.ai.ollama.chat.num-predict}; without that cap the small model can keep
 * generating until the request times out. A stuck call fails after the client read
 * timeout instead of hanging.
 *
 * @author DaShaun Carter
 */
@SpringBootTest(properties = "spring.http.clients.read-timeout=60s")
@Testcontainers
class OllamaAgentsMdIT {

	@Container
	@ServiceConnection
	static final OllamaContainer OLLAMA = OllamaContainerConfiguration.createContainer();

	@Autowired
	private ChatClient chatClient;

	@BeforeAll
	static void modelIsInImage() throws Exception {
		ExecResult list = OLLAMA.execInContainer("ollama", "list");
		assertThat(list.getStdout()).as("models baked into %s", OllamaContainerConfiguration.IMAGE)
			.contains(OllamaContainerConfiguration.MODEL);
	}

	@Test
	@Timeout(value = 2, unit = TimeUnit.MINUTES)
	void ollamaReturnsAResponse() {
		ChatResponse response = this.chatClient.prompt().user("Confirm that you are ready.").call().chatResponse();

		assertThat(response).isNotNull();
		assertThat(response.getResult().getOutput().getText()).isNotBlank();
		assertThat(response.getMetadata().getUsage().getCompletionTokens()).as("generated tokens (num-predict = 20)")
			.isPositive()
			.isLessThanOrEqualTo(20);
	}

}
