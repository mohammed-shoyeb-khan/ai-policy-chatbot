package com.intern.chatbot.web;

import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Who is calling? Used for the rate limit, the daily budget and conversation ownership.
 * - If the request has a valid "X-User-Id" header, that is the user.
 * - Otherwise the caller's IP address is used.
 * (There is no login in this project; a real system would use the logged-in user.)
 */
public final class UserIdResolver {

    public static final String HEADER = "X-User-Id";
    private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9_-]{1,64}$");

    private UserIdResolver() {
    }

    public static String resolve(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (header != null && VALID.matcher(header).matches()) {
            return header;
        }
        return "ip:" + request.getRemoteAddr();
    }
}
