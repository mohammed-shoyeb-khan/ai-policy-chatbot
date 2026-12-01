package com.intern.chatbot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import com.intern.chatbot.llm.LlmClient;
import com.intern.chatbot.prompt.PromptBuilder;

/**
 * A fake AI for tests - no internet, no cost, always the same result.
 *
 * - embed(): "bag of words" vectors, so texts sharing words are similar.
 * - chat():  returns the policy line from the context that shares the most words
 *            with the question, or the "not found" sentence if nothing matches.
 */
public class FakeLlmClient implements LlmClient {

    private static final int DIMENSIONS = 1024;
    private static final Set<String> STOP_WORDS = Set.of(
            "what", "the", "how", "does", "can", "are", "for", "and", "from", "you", "have", "with", "this", "that");

    public int chatCalls;
    public int embedCalls;
    public List<Message> lastPrompt = List.of();

    @Override
    public ChatResult chat(List<Message> messages, int maxOutputTokens) {
        chatCalls++;
        lastPrompt = messages;
        String system = messages.get(0).content();
        String question = messages.get(messages.size() - 1).content();
        Set<String> questionWords = new java.util.HashSet<>(words(question));

        String best = null;
        long bestOverlap = 1; // need at least 2 shared words
        for (String line : system.split("\n")) {
            if (!line.startsWith("[")) {
                continue;
            }
            long overlap = words(line).stream().distinct().filter(questionWords::contains).count();
            if (overlap > bestOverlap) {
                bestOverlap = overlap;
                best = line.substring(line.indexOf(']') + 2);
            }
        }
        int input = messages.stream().mapToInt(m -> m.content().length() / 4 + 4).sum();
        String answer = best == null ? PromptBuilder.NOT_FOUND : best;
        return new ChatResult(answer, input, Math.min(maxOutputTokens, answer.length() / 4 + 1));
    }

    @Override
    public EmbeddingResult embed(List<String> texts) {
        embedCalls++;
        List<float[]> vectors = new ArrayList<>();
        int tokens = 0;
        for (String text : texts) {
            float[] vector = new float[DIMENSIONS];
            for (String word : words(text)) {
                vector[Math.floorMod(word.hashCode(), DIMENSIONS)] += 1;
                tokens++;
            }
            vectors.add(vector);
        }
        return new EmbeddingResult(vectors, tokens);
    }

    static List<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z]+"))
                .filter(w -> w.length() > 2 && !STOP_WORDS.contains(w))
                .collect(Collectors.toList());
    }
}
