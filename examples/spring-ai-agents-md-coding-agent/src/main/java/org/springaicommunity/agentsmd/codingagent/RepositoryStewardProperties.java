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

package org.springaicommunity.agentsmd.codingagent;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

/**
 * Configuration properties for the repository steward.
 *
 * @param workspace root directory the steward may read and propose changes in
 * @param maxFileSize maximum size of a file the steward reads
 * @param maxReadLines maximum number of lines returned by one read
 * @param maxListEntries maximum number of entries returned by one listing
 * @param maxSearchMatches maximum number of matches returned by one search
 * @param maxSearchDepth maximum directory depth searched
 * @author DaShaun Carter
 */
@ConfigurationProperties("steward")
record RepositoryStewardProperties(Path workspace, DataSize maxFileSize, int maxReadLines, int maxListEntries,
		int maxSearchMatches, int maxSearchDepth) {

	RepositoryStewardProperties {
		if (workspace == null) {
			workspace = Path.of(".");
		}
		if (maxFileSize == null) {
			maxFileSize = DataSize.ofKilobytes(128);
		}
		if (maxReadLines <= 0) {
			maxReadLines = 200;
		}
		if (maxListEntries <= 0) {
			maxListEntries = 200;
		}
		if (maxSearchMatches <= 0) {
			maxSearchMatches = 50;
		}
		if (maxSearchDepth <= 0) {
			maxSearchDepth = 12;
		}
	}

}
