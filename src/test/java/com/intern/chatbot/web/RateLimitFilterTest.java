package com.intern.chatbot.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.intern.chatbot.TestFixtures;
import com.intern.chatbot.config.RateLimitProperties;
import com.intern.chatbot.usage.CostCalculator;
import com.intern.chatbot.usage.UsageTracker;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** Rate-limit test: the 11th request in a minute gets HTTP 429. */
class RateLimitFilterTest {

    private final UsageTracker usage = new UsageTracker(new TestFixtures.MutableClock(), TestFixtures.props(),
            new CostCalculator(TestFixtures.props()));
    private final RateLimitFilter filter = new RateLimitFilter(new RateLimitProperties(10), usage);

    private int send(String userId) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/chat");
        request.addHeader("X-User-Id", userId);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getStatus();
    }

    @Test
    void eleventhRequestInAMinuteIsRejected() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(send("alice")).isEqualTo(200);
        }
        assertThat(send("alice")).isEqualTo(429);
        assertThat(usage.report("alice").rateLimited()).isEqualTo(1);
    }

    @Test
    void eachUserHasTheirOwnLimit() throws Exception {
        for (int i = 0; i < 10; i++) {
            send("alice");
        }
        assertThat(send("alice")).isEqualTo(429);
        assertThat(send("bob")).isEqualTo(200);
    }

    @Test
    void otherEndpointsAreNotLimited() throws Exception {
        for (int i = 0; i < 20; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/usage");
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }
}
