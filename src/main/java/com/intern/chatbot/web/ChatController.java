package com.intern.chatbot.web;

import com.intern.chatbot.chat.ChatDtos.ChatRequest;
import com.intern.chatbot.chat.ChatDtos.ChatResponse;
import com.intern.chatbot.chat.ChatDtos.ConversationView;
import com.intern.chatbot.chat.ChatDtos.MessageView;
import com.intern.chatbot.chat.ChatDtos.NewConversation;
import com.intern.chatbot.chat.ChatService;
import com.intern.chatbot.memory.Conversation;
import com.intern.chatbot.memory.ConversationNotFoundException;
import com.intern.chatbot.memory.ConversationStore;
import com.intern.chatbot.usage.UsageTracker;
import com.intern.chatbot.usage.UsageTracker.UsageReport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The REST API:
 *   POST   /api/chat                  ask a question
 *   POST   /api/conversations         start a new conversation
 *   GET    /api/conversations/{id}    conversation history
 *   DELETE /api/conversations/{id}    clear a conversation
 *   GET    /api/usage                 token / cost usage
 *   DELETE /api/usage                 reset usage counters (for the experiment)
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    private final ConversationStore conversations;
    private final UsageTracker usage;

    public ChatController(ChatService chatService, ConversationStore conversations, UsageTracker usage) {
        this.chatService = chatService;
        this.conversations = conversations;
        this.usage = usage;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, HttpServletRequest http) {
        return chatService.chat(UserIdResolver.resolve(http), request);
    }

    @PostMapping("/conversations")
    public NewConversation newConversation(HttpServletRequest http) {
        return new NewConversation(conversations.create(UserIdResolver.resolve(http)).getId());
    }

    @GetMapping("/conversations/{id}")
    public ConversationView history(@PathVariable String id, HttpServletRequest http) {
        Conversation c = conversations.find(id, UserIdResolver.resolve(http))
                .orElseThrow(() -> new ConversationNotFoundException(id));
        var messages = c.getMessages().stream()
                .map(m -> new MessageView(m.role(), m.content(), m.time()))
                .toList();
        return new ConversationView(c.getId(), c.getCreatedAt(), messages.size(), messages);
    }

    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<Void> clear(@PathVariable String id, HttpServletRequest http) {
        if (!conversations.delete(id, UserIdResolver.resolve(http))) {
            throw new ConversationNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usage")
    public UsageReport usage(HttpServletRequest http) {
        return usage.report(UserIdResolver.resolve(http));
    }

    @DeleteMapping("/usage")
    public ResponseEntity<Void> resetUsage() {
        usage.reset();
        return ResponseEntity.noContent().build();
    }
}
