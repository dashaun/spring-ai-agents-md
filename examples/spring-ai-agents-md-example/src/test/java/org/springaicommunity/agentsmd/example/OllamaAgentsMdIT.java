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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test against a real Ollama model. A stuck model call fails after the client read
 * timeout instead of hanging, and a model that never becomes ready fails in
 * {@link #modelIsReady()} rather than in the AGENTS.md request.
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
	@Timeout(value = 3, unit = TimeUnit.MINUTES)
	static void modelIsReady() throws Exception {
		ExecResult list = OLLAMA.execInContainer("ollama", "list");
		assertThat(list.getStdout()).as("models baked into %s", OllamaContainerConfiguration.IMAGE)
			.contains(OllamaContainerConfiguration.MODEL);

		ExecResult warmUp = OLLAMA.execInContainer("timeout", "120", "ollama", "run",
				OllamaContainerConfiguration.MODEL, "Reply with OK.");
		assertThat(warmUp.getExitCode())
			.as("model warm-up exit code (124 means it did not answer within 120s); stderr: %s", warmUp.getStderr())
			.isZero();
	}

	@Test
	@Timeout(value = 2, unit = TimeUnit.MINUTES)
	void ollamaReturnsAResponse() {
		String response = this.chatClient.prompt().user("Confirm that you are ready.").call().content();

		assertThat(response).isNotBlank();
	}

}
