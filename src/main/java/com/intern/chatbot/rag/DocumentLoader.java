package com.intern.chatbot.rag;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/**
 * Steps 1 and 2 of RAG: load the policy files and cut them into chunks.
 *
 * Chunking strategy: the policy files have one rule per line ("Annual Leave: ..."),
 * so each line becomes one chunk. The document title is added in front of every chunk
 * so the chunk still makes sense on its own.
 */
@Component
public class DocumentLoader {

    /** Files in the folder that are NOT policies. */
    private static final Set<String> SKIPPED_FILES =
            Set.of("RAG_Validation_Questions.txt", "README_KNOWLEDGE_BASE.txt");

    /** Lines that appear in every file and contain no policy facts. */
    private static final List<String> SKIPPED_LINE_PREFIXES = List.of("Purpose:", "Important:");

    public List<DocumentChunk> load() {
        try {
            Resource[] files = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:knowledge-base/*.txt");
            Arrays.sort(files, Comparator.comparing(Resource::getFilename));

            List<DocumentChunk> chunks = new ArrayList<>();
            for (Resource file : files) {
                String name = file.getFilename();
                if (name == null || SKIPPED_FILES.contains(name)) {
                    continue;
                }
                String content = new String(file.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                chunks.addAll(chunk(name, content));
            }
            return chunks;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the knowledge base", e);
        }
    }

    /** Cut one file into chunks: one chunk per policy line. */
    public List<DocumentChunk> chunk(String fileName, String content) {
        List<String> lines = content.lines().map(String::trim).filter(l -> !l.isEmpty()).toList();
        if (lines.isEmpty()) {
            return List.of();
        }
        String title = lines.get(0);
        List<DocumentChunk> chunks = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (SKIPPED_LINE_PREFIXES.stream().anyMatch(line::startsWith)) {
                continue;
            }
            String id = fileName + "#" + (chunks.size() + 1);
            chunks.add(new DocumentChunk(id, fileName, title + " - " + line));
        }
        return chunks;
    }
}
