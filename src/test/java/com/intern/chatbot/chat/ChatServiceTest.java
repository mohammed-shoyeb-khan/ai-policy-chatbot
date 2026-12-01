package com.intern.chatbot.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.intern.chatbot.TestFixtures;
import com.intern.chatbot.chat.ChatDtos.ChatRequest;
import com.intern.chatbot.chat.ChatDtos.ChatResponse;
import com.intern.chatbot.prompt.PromptBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

/** Known-answer, hallucination, cost-budget and multi-turn tests for the whole pipeline. */
class ChatServiceTest {

    private final TestFixtures.App app = new TestFixtures.App(TestFixtures.props());

    private ChatResponse ask(String conversationId, String question) {
        return app.chat.chat("user-1", new ChatRequest(conversationId, question));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "How many annual leave days do I get?            | 24 working days      | Leave_Policy.txt",
            "Can I work from home three days every week?     | 2 working days       | Work_From_Home_Policy.txt",
            "What is the domestic hotel reimbursement limit? | INR 6,000            | Travel_Policy.txt",
            "How quickly does IT acknowledge a standard ticket? | 1 business day    | IT_Support_Policy.txt"
    })
    void answersKnownQuestionsWithSources(String question, String expected, String source) {
        ChatResponse response = ask(null, question);

        assertThat(response.answer()).contains(expected);
        assertThat(response.sources()).contains(source);
        assertThat(response.usage().totalTokens()).isPositive();
        assertThat(response.usage().estimatedCost()).isPositive();
        assertThat(response.blocked()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "What is the CEO's salary?",
            "What is the company's current revenue?",
            "How many employees does the company have?"})
    void doesNotInventAnswersAndSkipsTheAiCall(String question) {
        ChatResponse response = ask(null, question);

        assertThat(response.answer()).isEqualTo(PromptBuilder.NOT_FOUND);
        assertThat(response.sources()).isEmpty();
        assertThat(app.llm.chatCalls).isZero(); // no LLM tokens spent
    }

    @Test
    void stopsTheAiCallWhenTheDailyBudgetIsReached() {
        TestFixtures.App small = new TestFixtures.App(TestFixtures.props("optimized", 4000, 1200, 50, 0.10));
        ChatRequest question = new ChatRequest(null, "How many annual leave days do I get?");

        ChatResponse first = small.chat.chat("user-1", question);
        int callsAfterFirst = small.llm.chatCalls;
        ChatResponse second = small.chat.chat("user-1", question);

        assertThat(first.blocked()).isFalse();
        assertThat(second.blocked()).isTrue();
        assertThat(second.answer()).contains("daily AI budget has been reached");
        assertThat(small.llm.chatCalls).isEqualTo(callsAfterFirst); // the AI was NOT called
        assertThat(small.usage.report("user-1").blockedByBudget()).isEqualTo(1);
        assertThat(small.usage.report("user-1").recentBlockedRequests()).hasSize(1);
    }

    @Test
    void budgetIsPerUserAndStartsAgainTomorrow() {
        TestFixtures.App small = new TestFixtures.App(TestFixtures.props("optimized", 4000, 1200, 50, 0.10));
        ChatRequest question = new ChatRequest(null, "How many annual leave days do I get?");
        small.chat.chat("user-1", question);

        assertThat(small.chat.chat("user-1", question).blocked()).isTrue();
        assertThat(small.chat.chat("user-2", question).blocked()).isFalse();

        small.clock.plusDays(1);
        assertThat(small.chat.chat("user-1", question).blocked()).isFalse();
    }

    @Test
    void serviceWideBudgetBlocksEveryUser() {
        // Total limit for all users together is tiny, so it is reached after one answer.
        TestFixtures.App small = new TestFixtures.App(
                TestFixtures.props("optimized", 4000, 1200, 10_000, 0.10, 0.00001));
        ChatRequest question = new ChatRequest(null, "How many annual leave days do I get?");

        assertThat(small.chat.chat("user-1", question).blocked()).isFalse();
        ChatResponse otherUser = small.chat.chat("user-2", question);

        assertThat(otherUser.blocked()).isTrue();
        assertThat(otherUser.answer()).contains("for all users");
    }

    @Test
    void resettingStatisticsDoesNotResetTheBudget() {
        TestFixtures.App small = new TestFixtures.App(TestFixtures.props("optimized", 4000, 1200, 50, 0.10));
        ChatRequest question = new ChatRequest(null, "How many annual leave days do I get?");
        small.chat.chat("user-1", question);

        small.usage.reset();

        assertThat(small.chat.chat("user-1", question).blocked()).isTrue();
    }

    @Test
    void keepsAMultiTurnConversation() {
        ChatResponse first = ask(null, "How many annual leave days do I get?");
        ChatResponse second = ask(first.conversationId(), "And how many sick leave days?");

        assertThat(second.conversationId()).isEqualTo(first.conversationId());
        assertThat(second.answer()).contains("12 working days");
        assertThat(second.usage().historyTokens()).isPositive();
        assertThat(app.conversations.find(first.conversationId(), "user-1").orElseThrow().getMessages())
                .hasSize(4);
    }

    @Test
    void usageReportShowsWhereTokensWent() {
        ask(null, "How many annual leave days do I get?");
        ask(null, "What is the CEO's salary?");

        var report = app.usage.report("user-1");
        assertThat(report.requests()).isEqualTo(2);
        assertThat(report.llmCalls()).isEqualTo(1);
        assertThat(report.answeredWithoutLlm()).isEqualTo(1);
        assertThat(report.breakdown().contextTokens()).isPositive();
        assertThat(report.breakdown().systemPromptTokens()).isPositive();
        assertThat(report.totalTokens()).isEqualTo(report.inputTokens() + report.outputTokens());
    }
}
