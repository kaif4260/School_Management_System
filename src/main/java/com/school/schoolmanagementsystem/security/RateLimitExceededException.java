package com.school.schoolmanagementsystem.security;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RateLimitExceededException extends ResponseStatusException {

    private final long retryAfterSeconds;

    public RateLimitExceededException(long retryAfterSeconds) {
        super(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too many failed login attempts. Try again later."
        );

        this.retryAfterSeconds = Math.max(1, retryAfterSeconds);
    }

    @Override
    public HttpHeaders getHeaders() {

        HttpHeaders headers = new HttpHeaders();

        headers.set(
                "Retry-After",
                String.valueOf(retryAfterSeconds)
        );

        return headers;
    }
}