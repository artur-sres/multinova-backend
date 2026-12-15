package com.artur_sres.multinova.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class CorsConfigurationTests {
    @Test
    void acceptsOnlyConfiguredOrigins() {
        var security = new SecurityConfig(null);
        ReflectionTestUtils.setField(security, "allowedOrigins", "https://teste.example, http://localhost:5173");
        var cors = security.corsConfigurationSource().getCorsConfiguration(new MockHttpServletRequest());
        assertNotNull(cors);
        assertEquals("https://teste.example", cors.checkOrigin("https://teste.example"));
        assertEquals("http://localhost:5173", cors.checkOrigin("http://localhost:5173"));
        assertNull(cors.checkOrigin("https://outra.example"));
    }
}
