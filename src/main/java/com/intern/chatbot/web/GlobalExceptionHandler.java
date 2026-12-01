package com.intern.chatbot.web;

import java.util.Map;
import java.util.stream.Collectors;

import com.intern.chatbot.llm.LlmException;
import com.intern.chatbot.memory.ConversationNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Turns errors into clear JSON answers with the right HTTP status code.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Bad input, e.g. empty message -> 400. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message);
    }

    /** Broken JSON -> 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> unreadable(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "The request body is not valid JSON.");
    }

    /** Unknown conversation -> 404. */
    @ExceptionHandler(ConversationNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(ConversationNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "CONVERSATION_NOT_FOUND", e.getMessage());
    }

    /** Unknown web address (e.g. the browser asking for favicon.ico) -> 404, no error log. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> noResource(NoResourceFoundException e) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", "Not found.");
    }

    /** OpenAI problem -> 502 (the error is on the AI service side). */
    @ExceptionHandler(LlmException.class)
    public ResponseEntity<Map<String, String>> aiFailed(LlmException e) {
        return error(HttpStatus.BAD_GATEWAY, "AI_SERVICE_ERROR", e.getMessage());
    }

    /** Anything else -> 500, without showing internal details. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> unexpected(Exception e) {
        log.error("Unexpected error: {}", e.getClass().getSimpleName(), e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Something went wrong.");
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of("error", code, "message", message));
    }
}
