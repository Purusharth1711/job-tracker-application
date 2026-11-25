package com.purusharth.jobtracker.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-definitely-longer-than-32-chars";
    private static final String OTHER_SECRET = "a-completely-different-secret-key-also-longer-than-32-chars";

    @Test
    void generatedToken_containsTheEmail() {
        JwtService service = new JwtService(SECRET, 60_000);

        String token = service.generateToken("test@example.com");

        assertThat(service.extractEmail(token)).isEqualTo("test@example.com");
    }

    @Test
    void expiredToken_isRejected() {
        JwtService service = new JwtService(SECRET, -1_000);

        String token = service.generateToken("test@example.com");

        assertThatThrownBy(() -> service.extractEmail(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherKey_isRejected() {
        String token = new JwtService(OTHER_SECRET, 60_000).generateToken("test@example.com");
        JwtService service = new JwtService(SECRET, 60_000);

        assertThatThrownBy(() -> service.extractEmail(token)).isInstanceOf(JwtException.class);
    }
}