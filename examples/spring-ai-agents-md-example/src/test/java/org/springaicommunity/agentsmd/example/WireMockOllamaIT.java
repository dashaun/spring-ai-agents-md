/*
 * Copyright 2026 - 2026 the original author or authors.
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
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.testcontainers.containers.wait.strategy.Wait.forHttp;

@SpringBootTest
/**
 * Integration test for the example against a WireMock Ollama endpoint.
 * @author DaShaun Carter
 */
@Testcontainers
class WireMockOllamaIT {

	private static final int WIREMOCK_PORT = 8080;

	@Container
	static final GenericContainer<?> WIREMOCK = new GenericContainer<>(
			DockerImageName.parse("wiremock/wiremock:3.13.1"))
		.withCopyFileToContainer(MountableFile.forClasspathResource("wiremock"), "/home/wiremock/mappings")
		.withExposedPorts(WIREMOCK_PORT)
		.waitingFor(forHttp("/__admin/health").forPort(WIREMOCK_PORT).forStatusCode(200));

	@Autowired
	private ChatClient chatClient;

	@DynamicPropertySource
	static void configureOllama(DynamicPropertyRegistry registry) {
		registry.add("spring.ai.ollama.base-url",
				() -> "http://" + WIREMOCK.getHost() + ":" + WIREMOCK.getMappedPort(WIREMOCK_PORT));
		registry.add("spring.ai.ollama.chat.model", () -> "mock-agent");
	}

	@Test
	void sendsAgentsMdAsAnOllamaSystemMessage() {
		String response = this.chatClient.prompt().user("Confirm that you are ready.").call().content();

		assertThat(response).isEqualTo("AGENTS.md active: deterministic response");
	}

}
