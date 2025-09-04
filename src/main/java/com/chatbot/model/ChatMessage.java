package com.chatbot.model;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document("chat_messages")
public class ChatMessage {
	@Id
	private String id;
	private String sessionId; // link to ChatSession
	private String sender; // "USER" or "BOT"
	private String text;
	private Instant timestamp = Instant.now();

	public ChatMessage() {
	}

	public ChatMessage(String sessionId, String sender, String text) {
		this.sessionId = sessionId;
		this.sender = sender;
		this.text = text;
		this.timestamp = Instant.now();
	}

// getters/setters
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}
}