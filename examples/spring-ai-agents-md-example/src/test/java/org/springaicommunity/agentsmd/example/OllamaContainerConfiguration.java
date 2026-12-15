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

import java.time.Duration;

import org.slf4j.LoggerFactory;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.ollama.OllamaContainer;
import org.testcontainers.utility.DockerImageName;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
/**
 * Test container configuration for Ollama.
 * @author DaShaun Carter
 */
class OllamaContainerConfiguration {

	static final String IMAGE = "ghcr.io/dashaun/testcontainer-ollama-smollm2-135m:0.33.2";

	/**
	 * Model baked into {@link #IMAGE}. Keep in sync with
	 * {@code spring.ai.ollama.chat.model} in {@code application.properties}.
	 */
	static final String MODEL = "smollm2:135m-instruct-q4_0";

	@Bean
	@ServiceConnection
	OllamaContainer ollamaContainer() {
		return createContainer();
	}

	static OllamaContainer createContainer() {
		return new OllamaContainer(DockerImageName.parse(IMAGE).asCompatibleSubstituteFor("ollama/ollama"))
			.withStartupTimeout(Duration.ofMinutes(5))
			.withLogConsumer(new Slf4jLogConsumer(LoggerFactory.getLogger("ollama-container")));
	}

}
