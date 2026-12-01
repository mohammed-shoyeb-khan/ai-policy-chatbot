package com.intern.chatbot.memory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * One conversation. All messages are kept for the history API,
 * but only a controlled part is sent to the AI (see ConversationMemory).
 */
public class Conversation {

    /** One message: role is "user" or "assistant". */
    public record ChatMessage(String role, String content, Instant time) {
    }

    private final String id;
    private final String userId;
    private final Instant createdAt;
    private final List<ChatMessage> messages = new ArrayList<>();

    public Conversation(String id, String userId) {
        this.id = id;
        this.userId = userId;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public synchronized void addExchange(String question, String answer) {
        Instant now = Instant.now();
        messages.add(new ChatMessage("user", question, now));
        messages.add(new ChatMessage("assistant", answer, now));
    }

    /** A copy, so nobody changes the list by accident. */
    public synchronized List<ChatMessage> getMessages() {
        return List.copyOf(messages);
    }
}
