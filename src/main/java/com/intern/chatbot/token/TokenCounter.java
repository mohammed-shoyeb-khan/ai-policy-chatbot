package com.intern.chatbot.token;

import java.util.List;

import com.intern.chatbot.llm.LlmClient.Message;
import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingType;
import org.springframework.stereotype.Component;

/**
 * Counts tokens on our side, BEFORE calling the AI, so we can enforce limits.
 * (After the call we use the real numbers that OpenAI sends back.)
 */
@Component
public class TokenCounter {

    /** Each chat message costs a few extra tokens for its role/format. */
    private static final int TOKENS_PER_MESSAGE = 4;
    private static final int TOKENS_PER_REPLY = 3;

    private final Encoding encoding =
            Encodings.newDefaultEncodingRegistry().getEncoding(EncodingType.O200K_BASE);

    public int count(String text) {
        return (text == null || text.isEmpty()) ? 0 : encoding.countTokens(text);
    }

    /** Tokens for a whole list of chat messages, including format overhead. */
    public int count(List<Message> messages) {
        int total = TOKENS_PER_REPLY;
        for (Message m : messages) {
            total += TOKENS_PER_MESSAGE + count(m.content());
        }
        return total;
    }

    /** Messages only (no reply overhead) - used for history size. */
    public int countMessages(List<Message> messages) {
        int total = 0;
        for (Message m : messages) {
            total += TOKENS_PER_MESSAGE + count(m.content());
        }
        return total;
    }

    /** Cut a text so it is at most maxTokens long. */
    public String trimToTokens(String text, int maxTokens) {
        if (maxTokens <= 0 || text == null) {
            return "";
        }
        if (count(text) <= maxTokens) {
            return text;
        }
        return encoding.decode(encoding.encode(text, maxTokens).getTokens());
    }
}
