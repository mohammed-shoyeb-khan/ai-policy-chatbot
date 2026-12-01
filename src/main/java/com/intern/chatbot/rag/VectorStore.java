package com.intern.chatbot.rag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.intern.chatbot.llm.LlmClient;
import com.intern.chatbot.llm.LlmClient.EmbeddingResult;
import com.intern.chatbot.usage.UsageTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Steps 3 and 4 of RAG: embeddings + vector storage.
 *
 * A simple in-memory vector store. The knowledge base is tiny (about 30 chunks),
 * so a database like pgvector is not needed. Chunks are embedded once, the first
 * time someone asks a question (so the app can start even without an API key).
 */
@Component
public class VectorStore {

    private static final Logger log = LoggerFactory.getLogger(VectorStore.class);

    /** A chunk together with its similarity score (1.0 = same meaning). */
    public record ScoredChunk(DocumentChunk chunk, double score) {
    }

    private record Entry(DocumentChunk chunk, float[] vector) {
    }

    private final DocumentLoader loader;
    private final LlmClient llm;
    private final UsageTracker usage;
    private volatile List<Entry> entries;

    public VectorStore(DocumentLoader loader, LlmClient llm, UsageTracker usage) {
        this.loader = loader;
        this.llm = llm;
        this.usage = usage;
    }

    /** Find the k chunks whose meaning is closest to the question. */
    public List<ScoredChunk> search(float[] queryVector, int k) {
        List<ScoredChunk> scored = new ArrayList<>();
        for (Entry e : entries()) {
            scored.add(new ScoredChunk(e.chunk(), cosineSimilarity(queryVector, e.vector())));
        }
        scored.sort(Comparator.comparingDouble(ScoredChunk::score).reversed());
        return scored.subList(0, Math.min(k, scored.size()));
    }

    public int size() {
        return entries().size();
    }

    private List<Entry> entries() {
        if (entries == null) {
            synchronized (this) {
                if (entries == null) {
                    entries = buildIndex();
                }
            }
        }
        return entries;
    }

    private List<Entry> buildIndex() {
        List<DocumentChunk> chunks = loader.load();
        EmbeddingResult result = llm.embed(chunks.stream().map(DocumentChunk::text).toList());
        List<Entry> list = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            list.add(new Entry(chunks.get(i), result.vectors().get(i)));
        }
        usage.recordIndexing(result.tokens());
        log.info("Indexed {} chunks from the knowledge base ({} embedding tokens)", list.size(), result.tokens());
        return List.copyOf(list);
    }

    /** Cosine similarity: how close two vectors point in the same direction. */
    static double cosineSimilarity(float[] a, float[] b) {
        double dot = 0;
        double normA = 0;
        double normB = 0;
        for (int i = 0; i < Math.min(a.length, b.length); i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) {
            return 0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
