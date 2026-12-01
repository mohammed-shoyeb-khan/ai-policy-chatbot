package com.intern.chatbot.memory;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Keeps conversations in memory (they disappear when the app restarts).
 * Each conversation belongs to one user; other users cannot see it.
 */
@Component
public class ConversationStore {

    private final Map<String, Conversation> conversations = new ConcurrentHashMap<>();

    /** Start a new, empty conversation. */
    public Conversation create(String userId) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        Conversation conversation = new Conversation(id, userId);
        conversations.put(id, conversation);
        return conversation;
    }

    /**
     * Use the given conversation, or create it if the id is new.
     * If no id is given, a new conversation with a random id is made.
     */
    public Conversation getOrCreate(String id, String userId) {
        if (id == null || id.isBlank()) {
            return create(userId);
        }
        Conversation conversation = conversations.computeIfAbsent(id, key -> new Conversation(key, userId));
        if (!conversation.getUserId().equals(userId)) {
            throw new ConversationNotFoundException(id);
        }
        return conversation;
    }

    public Optional<Conversation> find(String id, String userId) {
        return Optional.ofNullable(conversations.get(id))
                .filter(c -> c.getUserId().equals(userId));
    }

    /** Clear (delete) a conversation. Returns false if it did not exist. */
    public boolean delete(String id, String userId) {
        return find(id, userId).map(c -> conversations.remove(id) != null).orElse(false);
    }
}
