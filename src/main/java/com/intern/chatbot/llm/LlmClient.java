package com.intern.chatbot.llm;

import java.util.List;

/**
 * The two things we need from an AI provider.
 * The real version is OpenAiClient. Tests use a fake version, so tests cost no money.
 */
public interface LlmClient {

    /** One message in a chat: role is "system", "user" or "assistant". */
    record Message(String role, String content) {
        public static Message system(String text) {
            return new Message("system", text);
        }

        public static Message user(String text) {
            return new Message("user", text);
        }

        public static Message assistant(String text) {
            return new Message("assistant", text);
        }
    }

    /** The AI's answer plus the real token counts reported by the provider. */
    record ChatResult(String text, int inputTokens, int outputTokens) {
    }

    /** One vector (list of numbers) per input text, plus tokens used. */
    record EmbeddingResult(List<float[]> vectors, int tokens) {
    }

    /** Ask the AI. maxOutputTokens limits how long the answer can be. */
    ChatResult chat(List<Message> messages, int maxOutputTokens);

    /** Turn texts into vectors so we can compare meaning. */
    EmbeddingResult embed(List<String> texts);
}
