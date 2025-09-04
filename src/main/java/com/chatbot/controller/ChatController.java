package com.chatbot.controller;

import com.chatbot.model.ChatMessage;
import com.chatbot.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
	private final ChatService chatService;

	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}

	@PostMapping
	public ResponseEntity<?> chat(@RequestBody Map<String, String> body) {
		String userId = body.getOrDefault("userId", "anon");
		String sessionId = body.get("sessionId"); // optional
		String message = body.getOrDefault("message", "");
		ChatMessage bot = chatService.handleMessage(userId, sessionId, message);
		return ResponseEntity.ok(Map.of("sessionId", bot.getSessionId(), "reply", bot.getText()));
	}

	@GetMapping("/history/{sessionId}")
	public ResponseEntity<List<ChatMessage>> history(@PathVariable String sessionId) {
		return ResponseEntity.ok(chatService.history(sessionId));
	}
}