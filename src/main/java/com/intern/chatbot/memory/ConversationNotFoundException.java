package com.intern.chatbot.memory;

/** Thrown when a conversation id does not exist (or belongs to another user). */
public class ConversationNotFoundException extends RuntimeException {

    public ConversationNotFoundException(String id) {
        super("Conversation not found: " + id);
    }
}
