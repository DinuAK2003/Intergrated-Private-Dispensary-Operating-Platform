package com.careflow.authentication_service;

import com.careflow.authentication_service.exception.RateLimitExceededException;
import com.careflow.authentication_service.service.PasswordResetRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordResetRateLimiterTest {

    private PasswordResetRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new PasswordResetRateLimiter();
    }

    @Test
    void shouldAllowThreeRequestsForSameEmail() {
        assertDoesNotThrow(() ->
                rateLimiter.checkLimit("doctor@example.com", "192.0.2.1"));

        assertDoesNotThrow(() ->
                rateLimiter.checkLimit("doctor@example.com", "192.0.2.1"));

        assertDoesNotThrow(() ->
                rateLimiter.checkLimit("doctor@example.com", "192.0.2.1"));
    }

    @Test
    void shouldBlockFourthRequestForSameEmail() {
        rateLimiter.checkLimit("doctor@example.com", "192.0.2.1");
        rateLimiter.checkLimit("doctor@example.com", "192.0.2.1");
        rateLimiter.checkLimit("doctor@example.com", "192.0.2.1");

        assertThrows(RateLimitExceededException.class, () ->
                rateLimiter.checkLimit("doctor@example.com", "192.0.2.1"));
    }

    @Test
    void shouldAllowTenRequestsFromSameIp() {
        for (int i = 1; i <= 10; i++) {
            int requestNumber = i;

            assertDoesNotThrow(() ->
                    rateLimiter.checkLimit(
                            "user" + requestNumber + "@example.com",
                            "192.0.2.10"
                    ));
        }
    }

    @Test
    void shouldBlockEleventhRequestFromSameIp() {
        for (int i = 1; i <= 10; i++) {
            rateLimiter.checkLimit(
                    "user" + i + "@example.com",
                    "192.0.2.10"
            );
        }

        assertThrows(RateLimitExceededException.class, () ->
                rateLimiter.checkLimit(
                        "another@example.com",
                        "192.0.2.10"
                ));
    }

    @Test
    void shouldAllowDifferentEmailsWithinTheirOwnLimits() {
        assertDoesNotThrow(() ->
                rateLimiter.checkLimit("doctor@example.com", "192.0.2.20"));

        assertDoesNotThrow(() ->
                rateLimiter.checkLimit("assistant@example.com", "192.0.2.20"));
    }
}