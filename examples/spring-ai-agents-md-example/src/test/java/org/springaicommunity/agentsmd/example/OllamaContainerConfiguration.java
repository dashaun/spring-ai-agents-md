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
class OllamaContainerConfiguration {

	static final String IMAGE = "ghcr.io/dashaun/testcontainer-ollama-smollm2-135m:0.33.2";

	/**
	 * Model baked into {@link #IMAGE}. Keep in sync with
	 * {@code spring.ai.ollama.chat.options.model} in {@code application.properties}.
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
