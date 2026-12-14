package com.artur_sres.multinova.security;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class AuthRateLimitFilterTests {
    @Test
    void limitsRequestsSeparatelyAndAllowsAgainAfterTheWindow() {
        AuthRateLimitFilter limiter = new AuthRateLimitFilter();
        long now = System.nanoTime();
        assertTrue(limiter.allow("1", "/auth/login", 2, now));
        assertTrue(limiter.allow("1", "/auth/login", 2, now));
        assertFalse(limiter.allow("1", "/auth/login", 2, now));
        assertTrue(limiter.allow("2", "/auth/login", 2, now));
        assertTrue(limiter.allow("1", "/auth/forgot-password", 2, now));
        assertTrue(limiter.allow("1", "/auth/login", 2, now + Duration.ofMinutes(15).toNanos()));
    }
}
