package com.intern.chatbot.llm;

/** Thrown when the AI service cannot be reached or returns an error. */
public class LlmException extends RuntimeException {

    public LlmException(String message) {
        super(message);
    }
}
