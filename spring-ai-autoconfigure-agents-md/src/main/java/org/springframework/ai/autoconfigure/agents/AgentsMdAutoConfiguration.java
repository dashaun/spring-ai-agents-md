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

import java.nio.file.Path;
import java.util.Map;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.ObservationRegistry;

import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdActivePath;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdAdvisorParams;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdSystemAdvisor;
import org.springframework.ai.autoconfigure.agents.advisor.AgentsMdTargetPathResolver;
import org.springframework.ai.autoconfigure.agents.advisor.DefaultAgentsMdTargetPathResolver;
import org.springframework.ai.autoconfigure.agents.config.AgentsMdProperties;
import org.springframework.ai.autoconfigure.agents.discovery.AgentsMdResolver;
import org.springframework.ai.autoconfigure.agents.discovery.FilesystemAgentsMdResolver;
import org.springframework.ai.autoconfigure.agents.parser.AgentsMdReader;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;

/**
 * Auto-configuration for loading AGENTS.md and making its instructions available to
 * Spring AI.
 *
 * @author DaShaun Carter
 */
@AutoConfiguration
@ConditionalOnClass(ChatClient.class)
@EnableConfigurationProperties(AgentsMdProperties.class)
@ConditionalOnProperty(prefix = "spring.ai.agents-md", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AgentsMdAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	AgentsMdReader agentsMdReader() {
		return new AgentsMdReader();
	}

	@Bean
	@ConditionalOnMissingBean
	AgentsMdResolver agentsMdResolver(AgentsMdReader reader, AgentsMdProperties properties,
			ResourceLoader resourceLoader) {
		FilesystemAgentsMdResolver resolver = new FilesystemAgentsMdResolver(reader, resourceLoader,
				properties.location(), properties.fallbackLocation(), workingDirectory(), properties.maxDepth(),
				properties.maxDocuments(), properties.maxDocumentSize().toBytes(), properties.maxTotalSize().toBytes());
		resolver.setCacheTtl(properties.cacheTtl());
		if (properties.boundary() != null) {
			resolver.setBoundary(Path.of(properties.boundary()));
		}
		return resolver;
	}

	@Bean
	@ConditionalOnMissingBean
	AgentsMdTargetPathResolver agentsMdTargetPathResolver() {
		return new DefaultAgentsMdTargetPathResolver(workingDirectory());
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnProperty(prefix = "spring.ai.agents-md", name = "inject-into-system-prompt", havingValue = "true",
			matchIfMissing = true)
	AgentsMdSystemAdvisor agentsMdSystemAdvisor(AgentsMdResolver resolver,
			AgentsMdTargetPathResolver targetPathResolver, ObjectProvider<ObservationRegistry> observationRegistry,
			ObjectProvider<MeterRegistry> meterRegistry, ApplicationEventPublisher eventPublisher) {
		return AgentsMdSystemAdvisor.builder()
			.resolver(resolver)
			.targetPathResolver(targetPathResolver)
			.observationRegistry(observationRegistry.getIfAvailable(() -> ObservationRegistry.NOOP))
			.meterRegistry(meterRegistry.getIfAvailable())
			.eventPublisher(eventPublisher)
			.build();
	}

	@Bean
	@ConditionalOnMissingBean(name = "agentsMdChatClientBuilderCustomizer")
	@ConditionalOnProperty(prefix = "spring.ai.agents-md", name = "inject-into-system-prompt", havingValue = "true",
			matchIfMissing = true)
	ChatClientBuilderCustomizer agentsMdChatClientBuilderCustomizer(AgentsMdSystemAdvisor advisor) {
		return (builder) -> {
			AgentsMdActivePath activePath = new AgentsMdActivePath();
			builder
				.defaultAdvisors((spec) -> spec.advisors(advisor).param(AgentsMdAdvisorParams.ACTIVE_PATH, activePath));
			builder.defaultToolContext(Map.of(AgentsMdAdvisorParams.ACTIVE_PATH, activePath));
		};
	}

	private static Path workingDirectory() {
		return Path.of(System.getProperty("user.dir"));
	}

}
