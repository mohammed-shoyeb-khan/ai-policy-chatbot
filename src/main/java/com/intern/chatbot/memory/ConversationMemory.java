package com.intern.chatbot.memory;

import java.util.ArrayList;
import java.util.List;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.llm.LlmClient.Message;
import com.intern.chatbot.memory.Conversation.ChatMessage;
import com.intern.chatbot.token.TokenCounter;
import org.springframework.stereotype.Component;

/**
 * Decides which part of the conversation is sent to the AI.
 *
 * Strategy (optimized mode):
 * 1. Recent window: the last N question+answer pairs are sent word for word.
 * 2. Summary: older messages are replaced by a short summary of the questions asked.
 *    The summary is built in code (no extra AI call), so it costs no extra tokens to make.
 * 3. Token cap: if the result is bigger than max-history-tokens, the oldest recent
 *    messages are dropped first, then the summary is shortened.
 *
 * Baseline mode sends the whole conversation, with no limits.
 */
@Component
public class ConversationMemory {

    private static final int MAX_SUMMARY_QUESTIONS = 10;
    private static final int MAX_QUESTION_CHARS = 120;

    /** The history to send, and how many tokens it uses. */
    public record History(List<Message> messages, int tokens, boolean summarized, int droppedMessages) {
    }

    private final AiProperties props;
    private final TokenCounter tokens;

    public ConversationMemory(AiProperties props, TokenCounter tokens) {
        this.props = props;
        this.tokens = tokens;
    }

    public History buildHistory(List<ChatMessage> all) {
        if (props.isBaseline()) {
            List<Message> everything = all.stream().map(ConversationMemory::toMessage).toList();
            return new History(everything, tokens.countMessages(everything), false, 0);
        }

        int keep = Math.max(0, props.recentExchanges() * 2);
        int split = Math.max(0, all.size() - keep);
        List<ChatMessage> older = all.subList(0, split);
        List<Message> recent = new ArrayList<>(all.subList(split, all.size()).stream()
                .map(ConversationMemory::toMessage).toList());

        String summary = summarize(older);
        int max = props.maxHistoryTokens();
        int dropped = 0;

        // Drop the oldest recent pairs until the history fits.
        while (!recent.isEmpty() && size(summary, recent) > max) {
            recent.remove(0);
            dropped++;
            if (!recent.isEmpty() && "assistant".equals(recent.get(0).role())) {
                recent.remove(0);
                dropped++;
            }
        }
        // Still too big? Shorten the summary.
        if (summary != null && size(summary, recent) > max) {
            int room = max - tokens.countMessages(recent) - 4;
            summary = room > 20 ? tokens.trimToTokens(summary, room) : null;
        }

        List<Message> result = new ArrayList<>();
        if (summary != null) {
            result.add(Message.system(summary));
        }
        result.addAll(recent);
        return new History(result, tokens.countMessages(result), summary != null, dropped);
    }

    /** A short, cheap summary: the earlier questions in a few words each. */
    static String summarize(List<ChatMessage> older) {
        List<String> questions = older.stream()
                .filter(m -> "user".equals(m.role()))
                .map(m -> shorten(m.content()))
                .toList();
        if (questions.isEmpty()) {
            return null;
        }
        List<String> last = questions.subList(Math.max(0, questions.size() - MAX_SUMMARY_QUESTIONS), questions.size());
        return "Summary of the earlier conversation - the user previously asked: \""
                + String.join("\"; \"", last) + "\".";
    }

    private int size(String summary, List<Message> recent) {
        int summaryTokens = summary == null ? 0 : tokens.count(summary) + 4;
        return summaryTokens + tokens.countMessages(recent);
    }

    private static String shorten(String text) {
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() > MAX_QUESTION_CHARS ? oneLine.substring(0, MAX_QUESTION_CHARS) + "..." : oneLine;
    }

    private static Message toMessage(ChatMessage m) {
        return new Message(m.role(), m.content());
    }
}
