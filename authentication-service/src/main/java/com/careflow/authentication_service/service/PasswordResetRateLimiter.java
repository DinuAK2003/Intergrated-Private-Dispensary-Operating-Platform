package com.careflow.authentication_service.service;

import com.careflow.authentication_service.exception.RateLimitExceededException;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Map;

@Service
public class PasswordResetRateLimiter {

    private static final int EMAIL_LIMIT = 3;
    private static final int IP_LIMIT = 10;

    private static final long WINDOW_MILLIS =
            15 * 60 * 1000L;

    private static final int MAX_TRACKED_KEYS = 10000;

    private static final String LIMIT_MESSAGE =
            "Too many password reset requests. Please try again later.";

    private final Map<String, RateLimitWindow> emailRequests =
            new HashMap<>();

    private final Map<String, RateLimitWindow> ipRequests =
            new HashMap<>();

    public synchronized void checkLimit(
            String email,
            String clientIp) {

        long now = System.currentTimeMillis();

        // Remove expired entries
        removeExpiredEntries(emailRequests, now);
        removeExpiredEntries(ipRequests, now);

        String emailKey = hashEmail(email);
        String ipKey = clientIp == null || clientIp.isBlank()
                ? "unknown"
                : clientIp;

        RateLimitWindow emailWindow =
                emailRequests.get(emailKey);

        RateLimitWindow ipWindow =
                ipRequests.get(ipKey);

        // Check email limit
        if (emailWindow != null
                && emailWindow.count >= EMAIL_LIMIT) {

            throw new RateLimitExceededException(LIMIT_MESSAGE);
        }

        // Check IP limit
        if (ipWindow != null
                && ipWindow.count >= IP_LIMIT) {

            throw new RateLimitExceededException(LIMIT_MESSAGE);
        }

        // Prevent unbounded memory usage
        if ((emailWindow == null
                && emailRequests.size() >= MAX_TRACKED_KEYS)
                || (ipWindow == null
                && ipRequests.size() >= MAX_TRACKED_KEYS)) {

            throw new RateLimitExceededException(LIMIT_MESSAGE);
        }

        // Record email request
        recordRequest(
                emailRequests,
                emailKey,
                emailWindow,
                now
        );

        // Record IP request
        recordRequest(
                ipRequests,
                ipKey,
                ipWindow,
                now
        );
    }

    private void recordRequest(
            Map<String, RateLimitWindow> requests,
            String key,
            RateLimitWindow window,
            long now) {

        if (window == null) {

            requests.put(
                    key,
                    new RateLimitWindow(now, 1)
            );

        } else {

            window.count++;
        }
    }

    private void removeExpiredEntries(
            Map<String, RateLimitWindow> requests,
            long now) {

        Iterator<Map.Entry<String, RateLimitWindow>> iterator =
                requests.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<String, RateLimitWindow> entry =
                    iterator.next();

            if (now - entry.getValue().windowStart
                    >= WINDOW_MILLIS) {

                iterator.remove();
            }
        }
    }

    private String hashEmail(String email) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    email.trim()
                            .toLowerCase()
                            .getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    private static class RateLimitWindow {

        private final long windowStart;
        private int count;

        private RateLimitWindow(
                long windowStart,
                int count) {

            this.windowStart = windowStart;
            this.count = count;
        }
    }
}