package com.intern.chatbot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Checks that the whole app can start (with a dummy key - no AI call is made). */
@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
class ChatbotApplicationTests {

    @Test
    void contextLoads() {
    }

}
