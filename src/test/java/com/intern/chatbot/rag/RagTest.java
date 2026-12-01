package com.intern.chatbot.rag;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.intern.chatbot.TestFixtures;
import com.intern.chatbot.rag.RetrievalService.RetrievalResult;
import com.intern.chatbot.rag.VectorStore.ScoredChunk;
import org.junit.jupiter.api.Test;

/** RAG retrieval tests: loading, chunking, search, filtering and de-duplication. */
class RagTest {

    @Test
    void loadsOnlyPolicyFilesAndSkipsBoilerplate() {
        List<DocumentChunk> chunks = new DocumentLoader().load();

        assertThat(chunks).isNotEmpty();
        assertThat(chunks).extracting(DocumentChunk::source)
                .contains("Leave_Policy.txt", "Travel_Policy.txt", "Work_From_Home_Policy.txt")
                .doesNotContain("RAG_Validation_Questions.txt", "README_KNOWLEDGE_BASE.txt");
        assertThat(chunks).noneMatch(c -> c.text().contains("Purpose:") || c.text().contains("Important:"));
    }

    @Test
    void eachChunkKeepsTheDocumentTitle() {
        List<DocumentChunk> chunks = new DocumentLoader()
                .chunk("Leave_Policy.txt", "Employee Leave Policy\n\nAnnual Leave: 24 days.\nSick Leave: 12 days.");

        assertThat(chunks).hasSize(2);
        assertThat(chunks.get(0).text()).isEqualTo("Employee Leave Policy - Annual Leave: 24 days.");
        assertThat(chunks.get(0).source()).isEqualTo("Leave_Policy.txt");
    }

    @Test
    void retrievesTheRightDocumentForAQuestion() {
        TestFixtures.App app = new TestFixtures.App(TestFixtures.props());

        RetrievalResult result = app.retrieval.retrieve("How many annual leave days do I get?");

        assertThat(result.chunks()).isNotEmpty();
        assertThat(result.chunks().get(0).chunk().source()).isEqualTo("Leave_Policy.txt");
        assertThat(result.chunks().get(0).chunk().text()).contains("24 working days");
        assertThat(result.chunks().size()).isLessThanOrEqualTo(app.props.maxContextChunks());
    }

    @Test
    void unrelatedQuestionFindsNothing() {
        TestFixtures.App app = new TestFixtures.App(TestFixtures.props());

        assertThat(app.retrieval.retrieve("What is the CEO's salary?").chunks()).isEmpty();
    }

    @Test
    void removesDuplicateChunks() {
        ScoredChunk a = scored("a", "Leave Policy - Annual Leave: Employees receive 24 working days per year.", 0.9);
        ScoredChunk copy = scored("b", "Leave Policy - Annual Leave: Employees receive 24 working days per year!", 0.8);
        ScoredChunk other = scored("c", "Travel Policy - Hotel: Up to INR 6,000 per night.", 0.7);

        List<ScoredChunk> result = RetrievalService.removeDuplicates(List.of(a, copy, other));

        assertThat(result).containsExactly(a, other);
    }

    @Test
    void cleansTheQuery() {
        assertThat(RetrievalService.cleanQuery("  How   many ### leave\tdays?? ***  "))
                .isEqualTo("How many leave days??");
    }

    private static ScoredChunk scored(String id, String text, double score) {
        return new ScoredChunk(new DocumentChunk(id, id + ".txt", text), score);
    }
}
