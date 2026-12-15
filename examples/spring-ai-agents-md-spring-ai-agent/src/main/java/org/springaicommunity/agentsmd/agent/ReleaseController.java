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

package org.springaicommunity.agentsmd.agent;

import org.springframework.ai.agent.Agent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Runs the release graph for a requested change.
 *
 * @author DaShaun Carter
 */
@RestController
class ReleaseController {

	private final Agent<String, String> releaseAgent;

	ReleaseController(@Qualifier("releaseAgent") Agent<String, String> releaseAgent) {
		this.releaseAgent = releaseAgent;
	}

	@PostMapping("/release")
	ReleaseResponse release(@RequestBody ReleaseRequest request) {
		return new ReleaseResponse(this.releaseAgent.result(request.change()).output());
	}

	record ReleaseRequest(String change) {
	}

	record ReleaseResponse(String notes) {
	}

}
