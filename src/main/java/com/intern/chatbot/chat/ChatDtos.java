package com.intern.chatbot.chat;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The shapes of the JSON that goes in and out of the API.
 * (DTO = Data Transfer Object.)
 */
public final class ChatDtos {

    private ChatDtos() {
    }

    /** POST /api/chat body. The rules below reject bad input with HTTP 400. */
    public record ChatRequest(
            @Size(max = 64)
            @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "may only contain letters, numbers, - and _")
            String conversationId,

            @NotBlank(message = "must not be empty")
            @Size(max = 1000, message = "must be at most 1000 characters")
            String message) {
    }

    /** POST /api/chat answer. */
    public record ChatResponse(
            String conversationId,
            String answer,
            List<String> sources,
            Usage usage,
            boolean blocked) {
    }

    /** Token and cost numbers for one request. */
    public record Usage(
            int inputTokens,
            int outputTokens,
            int totalTokens,
            double estimatedCost,
            int contextTokens,
            int historyTokens,
            int embeddingTokens,
            int contextChunks,
            String mode) {
    }

    /** GET /api/conversations/{id} answer. */
    public record ConversationView(String conversationId, Instant createdAt, int messageCount,
                                   List<MessageView> messages) {
    }

    public record MessageView(String role, String content, Instant time) {
    }

    /** POST /api/conversations answer. */
    public record NewConversation(String conversationId) {
    }
}
