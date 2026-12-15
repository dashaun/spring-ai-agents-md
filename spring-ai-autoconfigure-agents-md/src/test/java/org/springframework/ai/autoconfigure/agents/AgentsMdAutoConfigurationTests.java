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

package org.springframework.ai.autoconfigure.agents;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdAdvisorParams;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdSystemAdvisor;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdTargetPathResolver;
import org.springframework.ai.autoconfigure.agents.config.AgentsMdProperties;
import org.springframework.ai.autoconfigure.agents.discovery.AgentsMdResolver;
import org.springframework.ai.autoconfigure.agents.parser.AgentsMdReader;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.util.unit.DataSize;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Tests for the AGENTS.md auto-configuration.
 *
 * @author DaShaun Carter
 */
class AgentsMdAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(AgentsMdAutoConfiguration.class));

	@Test
	@SuppressWarnings("unchecked")
	void configuresResolverPropertiesAdvisorAndBuilderCustomizer() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.location=classpath:sample-agents.md")
			.run((context) -> {
				assertThat(context).hasSingleBean(AgentsMdReader.class)
					.hasSingleBean(AgentsMdResolver.class)
					.hasSingleBean(AgentsMdTargetPathResolver.class)
					.hasSingleBean(AgentsMdProperties.class)
					.hasSingleBean(AgentsMdSystemAdvisor.class)
					.hasSingleBean(ChatClientBuilderCustomizer.class);

				ChatClient.Builder builder = mock(ChatClient.Builder.class);
				context.getBean(ChatClientBuilderCustomizer.class).customize(builder);
				@SuppressWarnings("unchecked")
				var customizer = org.mockito.ArgumentCaptor.forClass(Consumer.class);
				verify(builder).defaultAdvisors(customizer.capture());
				ChatClient.AdvisorSpec advisorSpec = mock(ChatClient.AdvisorSpec.class);
				org.mockito.Mockito
					.when(advisorSpec.advisors(any(org.springframework.ai.chat.client.advisor.api.Advisor[].class)))
					.thenReturn(advisorSpec);
				customizer.getValue().accept(advisorSpec);
				verify(advisorSpec).advisors(context.getBean(AgentsMdSystemAdvisor.class));
				verify(advisorSpec).param(org.mockito.ArgumentMatchers.eq(AgentsMdAdvisorParams.ACTIVE_PATH), any());
				verify(builder).defaultToolContext(org.mockito.ArgumentMatchers
					.<Map<String, Object>>argThat((map) -> map.containsKey(AgentsMdAdvisorParams.ACTIVE_PATH)));
			});
	}

	@Test
	void backsOffWhenDisabled() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(AgentsMdReader.class)
				.doesNotHaveBean(AgentsMdResolver.class)
				.doesNotHaveBean(AgentsMdSystemAdvisor.class));
	}

	@Test
	void backsOffWhenSpringAiChatClientIsAbsent() {
		this.contextRunner.withClassLoader(new FilteredClassLoader(ChatClient.class))
			.run((context) -> assertThat(context).hasNotFailed()
				.doesNotHaveBean(AgentsMdReader.class)
				.doesNotHaveBean(AgentsMdResolver.class)
				.doesNotHaveBean(AgentsMdSystemAdvisor.class));
	}

	@Test
	void doesNotAttachAdvisorWhenPromptInjectionIsDisabled() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.inject-into-system-prompt=false")
			.run((context) -> assertThat(context).doesNotHaveBean(AgentsMdSystemAdvisor.class)
				.doesNotHaveBean(ChatClientBuilderCustomizer.class));
	}

	@Test
	void allowsOnlyTheAgentsMdCustomizerToBeOverridden() {
		this.contextRunner.withBean("otherCustomizer", ChatClientBuilderCustomizer.class, () -> (builder) -> {
		}).withBean("agentsMdChatClientBuilderCustomizer", ChatClientBuilderCustomizer.class, () -> (builder) -> {
		}).run((context) -> assertThat(context).getBeans(ChatClientBuilderCustomizer.class).hasSize(2));
	}

	@Test
	void propertiesExposeDocumentedDefaults() {
		AgentsMdProperties properties = AgentsMdProperties.defaults();

		assertThat(properties.enabled()).isTrue();
		assertThat(properties.location()).isNull();
		assertThat(properties.fallbackLocation()).isEqualTo("classpath:AGENTS.md");
		assertThat(properties.injectIntoSystemPrompt()).isTrue();
		assertThat(properties.maxDepth()).isEqualTo(32);
		assertThat(properties.maxDocuments()).isEqualTo(16);
		assertThat(properties.maxDocumentSize()).isEqualTo(DataSize.ofKilobytes(64));
		assertThat(properties.maxTotalSize()).isEqualTo(DataSize.ofKilobytes(256));
		assertThat(properties.cacheTtl()).isEqualTo(Duration.ZERO);
		assertThat(properties.boundary()).isNull();
	}

	@Test
	void bindsConfiguredValuesIntoTheImmutableProperties() {
		this.contextRunner
			.withPropertyValues("spring.ai.agents-md.max-depth=4", "spring.ai.agents-md.max-documents=2",
					"spring.ai.agents-md.max-document-size=1KB", "spring.ai.agents-md.cache-ttl=30s")
			.run((context) -> {
				AgentsMdProperties properties = context.getBean(AgentsMdProperties.class);
				assertThat(properties.maxDepth()).isEqualTo(4);
				assertThat(properties.maxDocuments()).isEqualTo(2);
				assertThat(properties.maxDocumentSize()).isEqualTo(DataSize.ofKilobytes(1));
				assertThat(properties.maxTotalSize()).isEqualTo(DataSize.ofKilobytes(256));
				assertThat(properties.cacheTtl()).isEqualTo(Duration.ofSeconds(30));
			});
	}

	@Test
	void bindsTheDiscoveryBoundaryIntoTheResolver(@TempDir Path temporaryDirectory) throws Exception {
		Path repository = Files.createDirectories(temporaryDirectory.resolve("repository"));
		Files.createDirectory(repository.resolve(".git"));
		Files.writeString(repository.resolve("AGENTS.md"), "# Repository instructions");
		Path application = Files.createDirectories(repository.resolve("application"));
		Files.writeString(application.resolve("AGENTS.md"), "# Application instructions");

		this.contextRunner.withPropertyValues("spring.ai.agents-md.boundary=" + application).run((context) -> {
			assertThat(context.getBean(AgentsMdProperties.class).boundary()).isEqualTo(application.toString());
			assertThat(context.getBean(AgentsMdResolver.class).resolve(application).resources())
				.extracting((resource) -> resource.document().content())
				.containsExactly("# Application instructions");
		});
	}

	@Test
	void rejectsBlankBoundaryDuringConfigurationBinding() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.boundary= ")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void propertiesRejectInvalidValuesWhenConstructedDirectly() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new AgentsMdProperties(null, " ", null, null, null, null, null, null, null, null))
			.withMessage("location must not be blank");
		assertThatIllegalArgumentException()
			.isThrownBy(() -> new AgentsMdProperties(null, null, null, null, null, 0, null, null, null, null))
			.withMessage("maxDocuments must be greater than zero");
		assertThatIllegalArgumentException().isThrownBy(
				() -> new AgentsMdProperties(null, null, null, null, null, null, null, DataSize.ofBytes(0), null, null))
			.withMessage("maxTotalSize must be between 1 byte and 2 GB");
	}

	@Test
	void rejectsInvalidSafetyLimitsDuringConfigurationBinding() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.max-depth=0")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void rejectsNegativeCacheTtlDuringConfigurationBinding() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.cache-ttl=-1s")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void rejectsBlankFallbackLocationDuringConfigurationBinding() {
		this.contextRunner.withPropertyValues("spring.ai.agents-md.fallback-location=")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void usesJacksonThree() throws Exception {
		assertThat(Class.forName("tools.jackson.databind.ObjectMapper")).isNotNull();
	}

	@Test
	void generatesSpringBootConfigurationAndAutoConfigurationMetadata() throws Exception {
		ClassLoader classLoader = getClass().getClassLoader();
		String configurationMetadata = new String(
				Objects.requireNonNull(classLoader.getResourceAsStream("META-INF/spring-configuration-metadata.json"))
					.readAllBytes(),
				StandardCharsets.UTF_8);
		String autoConfigurationMetadata = new String(Objects
			.requireNonNull(classLoader.getResourceAsStream("META-INF/spring-autoconfigure-metadata.properties"))
			.readAllBytes(), StandardCharsets.UTF_8);

		assertThat(configurationMetadata).contains("spring.ai.agents-md.max-depth",
				"spring.ai.agents-md.max-total-size", "spring.ai.agents-md.boundary",
				"Maximum number of directories inspected", "Maximum UTF-8 byte size of the complete injected context");
		assertThat(autoConfigurationMetadata).contains(AgentsMdAutoConfiguration.class.getName(), "ConditionalOnClass");
	}

}
