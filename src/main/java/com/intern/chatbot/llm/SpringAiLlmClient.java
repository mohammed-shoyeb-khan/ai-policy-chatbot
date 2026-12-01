package com.intern.chatbot.llm;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The real AI connection, using Spring AI's OpenAI support.
 * - ChatModel      -> sends the prompt to OpenAI and gets the answer + real token usage
 * - EmbeddingModel -> turns text into vectors for the search
 * Spring AI reads the API key and model names from application.yml (spring.ai.openai.*).
 */
@Component
public class SpringAiLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(SpringAiLlmClient.class);

    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;
    private final String model;
    private final Double temperature;

    public SpringAiLlmClient(ChatModel chatModel, EmbeddingModel embeddingModel,
                             @Value("${spring.ai.openai.chat.options.model}") String model,
                             @Value("${spring.ai.openai.chat.options.temperature:#{null}}") Double temperature) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
        this.model = model;
        this.temperature = temperature;
    }

    @Override
    public ChatResult chat(List<Message> messages, int maxOutputTokens) {
        List<org.springframework.ai.chat.messages.Message> springMessages = new ArrayList<>();
        for (Message m : messages) {
            springMessages.add(switch (m.role()) {
                case "system" -> new SystemMessage(m.content());
                case "assistant" -> new AssistantMessage(m.content());
                default -> new UserMessage(m.content());
            });
        }
        // Options for this request. The model must be set here too: per-request options replace
        // Spring AI's defaults, and without it Spring AI would use its own default model.
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .maxCompletionTokens(maxOutputTokens)   // max-output-tokens from application.yml
                .build();

        try {
            ChatResponse response = chatModel.call(new Prompt(springMessages, options));
            String text = response.getResult() == null ? "" : response.getResult().getOutput().getText();
            Usage usage = response.getMetadata().getUsage();
            return new ChatResult(
                    text == null ? "" : text.trim(),
                    orZero(usage == null ? null : usage.getPromptTokens()),
                    orZero(usage == null ? null : usage.getCompletionTokens()));
        } catch (RuntimeException e) {
            // Log only the error type - never the prompt or the key.
            log.warn("Chat call failed: {}", e.getClass().getSimpleName());
            throw new LlmException("The AI service failed: " + e.getMessage());
        }
    }

    @Override
    public EmbeddingResult embed(List<String> texts) {
        try {
            EmbeddingResponse response = embeddingModel.embedForResponse(texts);
            List<float[]> vectors = response.getResults().stream().map(Embedding::getOutput).toList();
            Usage usage = response.getMetadata().getUsage();
            return new EmbeddingResult(vectors, orZero(usage == null ? null : usage.getPromptTokens()));
        } catch (RuntimeException e) {
            log.warn("Embedding call failed: {}", e.getClass().getSimpleName());
            throw new LlmException("The AI service failed: " + e.getMessage());
        }
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }
}
