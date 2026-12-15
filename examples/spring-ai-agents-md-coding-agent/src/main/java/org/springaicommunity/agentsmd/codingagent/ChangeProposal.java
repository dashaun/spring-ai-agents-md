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

/**
 * A pending change proposal.
 *
 * @param id the proposal identifier
 * @param path the target file path
 * @param before the file content before the change
 * @param after the proposed file content
 * @param expectedDigest digest of the file content the proposal was based on
 * @param createsFile whether the proposal creates a new file
 * @author DaShaun Carter
 */
record ChangeProposal(String id, Path path, String before, String after, String expectedDigest, boolean createsFile) {
}
