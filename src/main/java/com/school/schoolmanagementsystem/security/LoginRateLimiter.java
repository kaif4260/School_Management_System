package com.school.schoolmanagementsystem.security;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);
    private static final int MAX_TRACKED_KEYS = 10_000;

    private final ConcurrentHashMap<String, AttemptRecord> attempts =
            new ConcurrentHashMap<>();

    public synchronized boolean isBlocked(String key) {

        cleanupExpiredRecords();

        AttemptRecord record = attempts.get(key);

        if (record != null && record.lockedUntil != null) {
            return Instant.now().isBefore(record.lockedUntil);
        }

        // Fail closed for new keys if tracking capacity is exhausted.
        return record == null && attempts.size() >= MAX_TRACKED_KEYS;
    }

    public synchronized void recordFailure(String key) {

        cleanupExpiredRecords();

        Instant now = Instant.now();
        AttemptRecord record = attempts.get(key);

        if (record == null) {

            if (attempts.size() >= MAX_TRACKED_KEYS) {
                return;
            }

            record = new AttemptRecord(now);
            attempts.put(key, record);
        }

        if (now.isAfter(record.windowStarted.plus(WINDOW))) {
            record = new AttemptRecord(now);
            attempts.put(key, record);
        }

        record.failures++;

        if (record.failures >= MAX_ATTEMPTS) {
            record.lockedUntil = now.plus(LOCK_DURATION);
        }
    }

    public synchronized void recordSuccess(String key) {
        attempts.remove(key);
    }

    public synchronized long getRemainingSeconds(String key) {

        AttemptRecord record = attempts.get(key);

        if (record == null) {

            if (attempts.size() >= MAX_TRACKED_KEYS) {
                return LOCK_DURATION.getSeconds();
            }

            return 0;
        }

        if (record.lockedUntil == null) {
            return 0;
        }

        long remaining = Duration.between(
                Instant.now(),
                record.lockedUntil
        ).getSeconds();

        return Math.max(1, remaining);
    }

    private void cleanupExpiredRecords() {

        Instant now = Instant.now();

        attempts.entrySet().removeIf(entry -> {

            AttemptRecord record = entry.getValue();

            if (record.lockedUntil != null) {
                return !now.isBefore(record.lockedUntil);
            }

            return now.isAfter(record.windowStarted.plus(WINDOW));
        });
    }

    private static class AttemptRecord {

        private final Instant windowStarted;
        private int failures;
        private Instant lockedUntil;

        private AttemptRecord(Instant windowStarted) {
            this.windowStarted = windowStarted;
            this.failures = 0;
        }
    }
}