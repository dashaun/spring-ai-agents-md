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

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP endpoint exposing the example chat client.
 *
 * @author DaShaun Carter
 */
@RestController
class ChatController {

	private final ChatClient chatClient;

	ChatController(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	@PostMapping("/chat")
	ChatResponse chat(@RequestBody ChatRequest request) {
		Assert.hasText(request.message(), "message must not be blank");
		return new ChatResponse(this.chatClient.prompt().user(request.message()).call().content());
	}

	record ChatRequest(String message) {
	}

	record ChatResponse(String content) {
	}

}
