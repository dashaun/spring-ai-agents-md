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
