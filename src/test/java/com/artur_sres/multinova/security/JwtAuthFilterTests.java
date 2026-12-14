package com.artur_sres.multinova.security;

import com.artur_sres.multinova.domain.User;
import com.artur_sres.multinova.repository.UserRepository;
import com.artur_sres.multinova.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class JwtAuthFilterTests {
    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }

    @Test
    void rejectsAnExistingTokenAfterSessionsAreRevoked() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setIsVerified(true);
        UserRepository repository = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> method.getName().equals("findById") ? Optional.of(user) : null);
        JwtService jwt = new JwtService();
        ReflectionTestUtils.setField(jwt, "secret", "01234567890123456789012345678901");
        ReflectionTestUtils.setField(jwt, "expiration", 60000L);
        String token = jwt.generateToken(user);
        JwtAuthFilter filter = new JwtAuthFilter(jwt, repository);

        filter.doFilter(request(token), new MockHttpServletResponse(), new MockFilterChain());
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        SecurityContextHolder.clearContext();
        user.revokeSessions();
        filter.doFilter(request(token), new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private MockHttpServletRequest request(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }
}
