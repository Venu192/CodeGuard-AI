package com.codereview.agent.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    @Test
    void shouldGenerateAndValidateToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret("this-is-a-secure-test-secret-key-at-least-32-bytes");
        props.setExpirationMs(3600000L);

        JwtTokenProvider provider = new JwtTokenProvider(props);
        UserPrincipal principal = new UserPrincipal(
            42L, "Jane Doe", "jane@example.com", "hashed", true,
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        String token = provider.generateToken(principal);
        assertNotNull(token);
        assertTrue(provider.validateToken(token));
        assertEquals(42L, provider.getUserIdFromToken(token));
    }

    @Test
    void shouldRejectTamperedToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret("this-is-a-secure-test-secret-key-at-least-32-bytes");
        props.setExpirationMs(3600000L);

        JwtTokenProvider provider = new JwtTokenProvider(props);
        assertFalse(provider.validateToken("invalid.jwt.token"));
    }
}
