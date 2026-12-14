package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTests {
    @Test
    void validatesTokenAndExtractsIdentityTogether() {
        JwtService service = service();
        User user = new User();
        user.setId(42L);
        user.setEmail("test@example.com");
        var claims = service.verifiedClaims(service.generateToken(user)).orElseThrow();
        assertEquals(42L, claims.get("id", Long.class));
        assertEquals(0L, claims.get("version", Long.class));
        assertEquals("test@example.com", claims.getSubject());
    }

    @Test
    void rejectsInvalidToken() {
        assertTrue(service().verifiedClaims("invalid").isEmpty());
    }

    private JwtService service() {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(service, "expiration", 60000L);
        return service;
    }
}
