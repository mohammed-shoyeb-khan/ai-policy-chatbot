package com.intern.chatbot.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.intern.chatbot.FakeLlmClient;
import com.intern.chatbot.llm.LlmClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Controller tests: the real Spring app, but with the fake AI (no internet, no cost). */
@SpringBootTest(properties = {"spring.ai.openai.api-key=test-key", "ai.min-similarity=0.35"})
class ChatControllerTest {

    @TestConfiguration
    static class FakeAi {
        @Bean
        @Primary
        LlmClient fakeLlmClient() {
            return new FakeLlmClient();
        }
    }

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private RateLimitFilter rateLimitFilter;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(rateLimitFilter).build();
    }

    private String chatJson(String conversationId, String message) {
        return """
                {"conversationId": "%s", "message": "%s"}""".formatted(conversationId, message);
    }

    @Test
    void answersAQuestionWithSourcesAndUsage() throws Exception {
        mvc.perform(post("/api/chat").header("X-User-Id", "controller-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chatJson("abc123", "How many annual leave days do I get?")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("abc123"))
                .andExpect(jsonPath("$.answer").value(containsString("24 working days")))
                .andExpect(jsonPath("$.sources").value(hasItem("Leave_Policy.txt")))
                .andExpect(jsonPath("$.usage.totalTokens").isNumber())
                .andExpect(jsonPath("$.usage.estimatedCost").isNumber());
    }

    @Test
    void rejectsAnEmptyMessage() throws Exception {
        mvc.perform(post("/api/chat").header("X-User-Id", "controller-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chatJson("abc", "   ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void historyAndClearWork() throws Exception {
        mvc.perform(post("/api/chat").header("X-User-Id", "controller-3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chatJson("conv-3", "How many annual leave days do I get?")))
                .andExpect(status().isOk());

        mvc.perform(get("/api/conversations/conv-3").header("X-User-Id", "controller-3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messageCount").value(2));

        // Another user cannot see it.
        mvc.perform(get("/api/conversations/conv-3").header("X-User-Id", "someone-else"))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/conversations/conv-3").header("X-User-Id", "controller-3"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/conversations/conv-3").header("X-User-Id", "controller-3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void usageEndpointReturnsNumbers() throws Exception {
        mvc.perform(get("/api/usage").header("X-User-Id", "controller-4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requests").isNumber())
                .andExpect(jsonPath("$.breakdown.contextTokens").isNumber())
                .andExpect(jsonPath("$.today.tokenLimit").value(10000));
    }

    @Test
    void rateLimitReturns429() throws Exception {
        for (int i = 0; i < 10; i++) {
            mvc.perform(post("/api/chat").header("X-User-Id", "controller-5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(chatJson("", "What is the CEO's salary?")));
        }
        mvc.perform(post("/api/chat").header("X-User-Id", "controller-5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chatJson("", "What is the CEO's salary?")))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("RATE_LIMIT_EXCEEDED"));
    }
}
