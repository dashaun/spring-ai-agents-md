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

package org.springframework.ai.autoconfigure.agents.config;

import java.time.Duration;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;

/**
 * Configuration properties for AGENTS.md support.
 *
 * <p>
 * Wrapper types are used so that {@code null} means "not set": the compact constructor
 * then applies the documented default, whether the record is bound by Spring Boot or
 * created directly.
 *
 * @param enabled Whether AGENTS.md auto-configuration is enabled.
 * @param location Explicit Spring resource location that replaces filesystem discovery
 * and fallback selection completely.
 * @param fallbackLocation Resource consulted only when no applicable filesystem AGENTS.md
 * exists.
 * @param injectIntoSystemPrompt Whether the resolved instructions are automatically
 * attached to ChatClient.
 * @param maxDepth Maximum number of directories inspected from the target toward its
 * boundary.
 * @param maxDocuments Maximum number of AGENTS.md documents composed for one target.
 * @param maxDocumentSize Maximum UTF-8 byte size accepted for an individual AGENTS.md
 * document.
 * @param maxTotalSize Maximum UTF-8 byte size of the complete injected context, including
 * the precedence envelope and source headings.
 * @param cacheTtl TTL for cached resolution results; zero disables caching.
 * @param boundary Directory where filesystem discovery stops instead of the repository
 * root; relative paths resolve against the working directory.
 * @author DaShaun Carter
 */
@ConfigurationProperties(AgentsMdProperties.CONFIG_PREFIX)
public record AgentsMdProperties(@DefaultValue("true") Boolean enabled, @Nullable String location,
		@DefaultValue(AgentsMdProperties.DEFAULT_FALLBACK_LOCATION) String fallbackLocation,
		@DefaultValue("true") Boolean injectIntoSystemPrompt, @DefaultValue("32") Integer maxDepth,
		@DefaultValue("16") Integer maxDocuments, @DefaultValue("64KB") DataSize maxDocumentSize,
		@DefaultValue("256KB") DataSize maxTotalSize, @DefaultValue("0s") Duration cacheTtl,
		@Nullable String boundary) {

	/**
	 * Configuration prefix for AGENTS.md properties.
	 */
	public static final String CONFIG_PREFIX = "spring.ai.agents-md";

	/**
	 * Default fallback resource location.
	 */
	public static final String DEFAULT_FALLBACK_LOCATION = "classpath:AGENTS.md";

	/**
	 * Default maximum directory depth.
	 */
	public static final int DEFAULT_MAX_DEPTH = 32;

	/**
	 * Default maximum number of composed documents.
	 */
	public static final int DEFAULT_MAX_DOCUMENTS = 16;

	/**
	 * Default maximum size of one document.
	 */
	public static final DataSize DEFAULT_MAX_DOCUMENT_SIZE = DataSize.ofKilobytes(64);

	/**
	 * Default maximum size of the complete injected context.
	 */
	public static final DataSize DEFAULT_MAX_TOTAL_SIZE = DataSize.ofKilobytes(256);

	/**
	 * Applies defaults for unset values and validates the configured limits.
	 * @throws IllegalArgumentException if a value is outside its allowed range
	 */
	public AgentsMdProperties {
		if (enabled == null) {
			enabled = Boolean.TRUE;
		}
		if (location != null && location.isBlank()) {
			throw new IllegalArgumentException("location must not be blank");
		}
		if (fallbackLocation == null) {
			fallbackLocation = DEFAULT_FALLBACK_LOCATION;
		}
		else if (fallbackLocation.isBlank()) {
			throw new IllegalArgumentException("fallbackLocation must not be blank");
		}
		if (injectIntoSystemPrompt == null) {
			injectIntoSystemPrompt = Boolean.TRUE;
		}
		maxDepth = positive(maxDepth, DEFAULT_MAX_DEPTH, "maxDepth");
		maxDocuments = positive(maxDocuments, DEFAULT_MAX_DOCUMENTS, "maxDocuments");
		maxDocumentSize = validSize(maxDocumentSize, DEFAULT_MAX_DOCUMENT_SIZE, "maxDocumentSize");
		maxTotalSize = validSize(maxTotalSize, DEFAULT_MAX_TOTAL_SIZE, "maxTotalSize");
		if (cacheTtl == null) {
			cacheTtl = Duration.ZERO;
		}
		else if (cacheTtl.isNegative()) {
			throw new IllegalArgumentException("cacheTtl must not be negative");
		}
		if (boundary != null && boundary.isBlank()) {
			throw new IllegalArgumentException("boundary must not be blank");
		}
	}

	/**
	 * Create properties with every value set to its default.
	 * @return the default properties
	 */
	public static AgentsMdProperties defaults() {
		return new AgentsMdProperties(null, null, null, null, null, null, null, null, null, null);
	}

	private static Integer positive(@Nullable Integer value, int defaultValue, String name) {
		if (value == null) {
			return defaultValue;
		}
		if (value < 1) {
			throw new IllegalArgumentException(name + " must be greater than zero");
		}
		return value;
	}

	private static DataSize validSize(@Nullable DataSize size, DataSize defaultValue, String name) {
		if (size == null) {
			return defaultValue;
		}
		if (size.toBytes() < 1 || size.toBytes() >= Integer.MAX_VALUE) {
			throw new IllegalArgumentException(name + " must be between 1 byte and 2 GB");
		}
		return size;
	}

}
