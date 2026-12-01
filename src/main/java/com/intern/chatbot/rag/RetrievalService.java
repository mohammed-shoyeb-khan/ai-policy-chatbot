package com.intern.chatbot.rag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import com.intern.chatbot.config.AiProperties;
import com.intern.chatbot.llm.LlmClient;
import com.intern.chatbot.llm.LlmClient.EmbeddingResult;
import com.intern.chatbot.rag.VectorStore.ScoredChunk;
import org.springframework.stereotype.Service;

/**
 * Steps 5 and 6 of RAG: retrieval + context filtering.
 *
 * question -> query cleanup -> vector search (top K)
 *          -> drop weak matches -> drop duplicates -> keep at most max-context-chunks
 *
 * In baseline mode the filters are switched off, so more text is sent to the AI.
 */
@Service
public class RetrievalService {

    /** Two chunks sharing this much of their words count as duplicates. */
    static final double DUPLICATE_OVERLAP = 0.8;

    /** What retrieval found, and how many embedding tokens it cost. */
    public record RetrievalResult(String cleanedQuery,
                                  List<ScoredChunk> chunks,
                                  int retrievedCount,
                                  int embeddingTokens) {
    }

    private final VectorStore store;
    private final LlmClient llm;
    private final AiProperties props;

    public RetrievalService(VectorStore store, LlmClient llm, AiProperties props) {
        this.store = store;
        this.llm = llm;
        this.props = props;
    }

    public RetrievalResult retrieve(String question) {
        String cleaned = cleanQuery(question);
        EmbeddingResult embedding = llm.embed(List.of(cleaned));

        int k = props.isBaseline() ? props.baseline().topK() : props.topK();
        List<ScoredChunk> hits = store.search(embedding.vectors().get(0), k);
        int retrievedCount = hits.size();

        if (!props.isBaseline()) {
            hits = hits.stream().filter(h -> h.score() >= props.minSimilarity()).toList();
            hits = removeDuplicates(hits);
            hits = hits.subList(0, Math.min(props.maxContextChunks(), hits.size()));
        }
        return new RetrievalResult(cleaned, hits, retrievedCount, embedding.tokens());
    }

    /** Remove strange characters and extra spaces. */
    public static String cleanQuery(String question) {
        if (question == null) {
            return "";
        }
        return question
                .replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", " ")  // invisible control characters
                .replaceAll("[^\\p{L}\\p{N}\\s?.,'’:/%-]", " ") // symbols like ### or ***
                .replaceAll("\\s+", " ")                       // many spaces -> one space
                .trim();
    }

    /**
     * Keep the best-scoring chunk and drop any later chunk whose words overlap
     * with an already-kept chunk by DUPLICATE_OVERLAP or more (Jaccard similarity).
     */
    public static List<ScoredChunk> removeDuplicates(List<ScoredChunk> hits) {
        List<ScoredChunk> kept = new ArrayList<>();
        List<Set<String>> keptWords = new ArrayList<>();
        for (ScoredChunk hit : hits) {
            Set<String> words = words(hit.chunk().text());
            boolean duplicate = keptWords.stream().anyMatch(w -> overlap(w, words) >= DUPLICATE_OVERLAP);
            if (!duplicate) {
                kept.add(hit);
                keptWords.add(words);
            }
        }
        return kept;
    }

    static Set<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(w -> !w.isBlank())
                .collect(Collectors.toSet());
    }

    static double overlap(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 1.0;
        }
        Set<String> common = new HashSet<>(a);
        common.retainAll(b);
        Set<String> all = new HashSet<>(a);
        all.addAll(b);
        return (double) common.size() / all.size();
    }
}
