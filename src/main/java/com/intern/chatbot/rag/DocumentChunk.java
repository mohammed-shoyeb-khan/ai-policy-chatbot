package com.intern.chatbot.rag;

/**
 * One small piece of a policy file.
 * source = the file name (shown to the user as the answer's source).
 */
public record DocumentChunk(String id, String source, String text) {
}
