package com.ander.baseframework.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "this-is-a-test-secret-key-for-jwt!!".getBytes());
        provider = new JwtTokenProvider(secret, 3600_000L);
        provider.init();
    }

    @Test
    void createToken_shouldReturnNonBlankToken() {
        String token = provider.createToken(1L, "admin", Set.of("USER:READ"));
        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void parseToken_shouldReturnCorrectClaims() {
        Set<String> permissions = new HashSet<>();
        permissions.add("USER:READ");
        permissions.add("USER:WRITE");
        String token = provider.createToken(42L, "testuser", permissions);
        Claims claims = provider.parseToken(token);

        assertThat(claims.getSubject()).isEqualTo("42");
        assertThat(claims.get("username", String.class)).isEqualTo("testuser");

        @SuppressWarnings("unchecked")
        List<String> parsedPermissions = claims.get("permissions", List.class);
        assertThat(parsedPermissions).containsExactlyInAnyOrder("USER:READ", "USER:WRITE");
    }

    @Test
    void parseToken_shouldHaveIssuedAtAndExpiration() {
        String token = provider.createToken(1L, "admin", Set.of("USER:READ"));
        Claims claims = provider.parseToken(token);

        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void validateToken_validToken_shouldReturnTrue() {
        String token = provider.createToken(1L, "admin", Set.of("USER:READ"));
        assertThat(provider.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_expiredToken_shouldReturnFalse() throws InterruptedException {
        String secret = Base64.getEncoder().encodeToString(
                "this-is-a-test-secret-key-for-jwt!!".getBytes());
        JwtTokenProvider shortLived = new JwtTokenProvider(secret, -1000L); // expired 1s ago
        shortLived.init();
        String token = shortLived.createToken(1L, "admin", Set.of());
        assertThat(shortLived.validateToken(token)).isFalse();
    }

    @Test
    void validateToken_tamperedToken_shouldReturnFalse() {
        String token = provider.createToken(1L, "admin", Set.of("USER:READ"));
        String tampered = token.substring(0, token.length() - 1) + "X";
        assertThat(provider.validateToken(tampered)).isFalse();
    }

    @Test
    void validateToken_nullToken_shouldReturnFalse() {
        assertThat(provider.validateToken(null)).isFalse();
    }

    @Test
    void validateToken_emptyToken_shouldReturnFalse() {
        assertThat(provider.validateToken("")).isFalse();
    }

    @Test
    void validateToken_garbageToken_shouldReturnFalse() {
        assertThat(provider.validateToken("not.a.jwt.token")).isFalse();
    }

    @Test
    void parseToken_wrongSignature_shouldThrow() {
        String otherSecret = Base64.getEncoder().encodeToString(
                "other-secret-key-for-testing-only!".getBytes());
        JwtTokenProvider other = new JwtTokenProvider(otherSecret, 3600_000L);
        other.init();
        String token = other.createToken(1L, "admin", Set.of());

        assertThatThrownBy(() -> provider.parseToken(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void createToken_emptyPermissions_shouldWork() {
        String token = provider.createToken(1L, "admin", Set.of());
        Claims claims = provider.parseToken(token);

        @SuppressWarnings("unchecked")
        List<String> permissions = claims.get("permissions", List.class);
        assertThat(permissions).isEmpty();
    }

    @Test
    void tokenExpiration_shouldBeCorrect() {
        String token = provider.createToken(1L, "admin", Set.of());
        Claims claims = provider.parseToken(token);

        long diff = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertThat(diff).isEqualTo(3600_000L);
    }

    @Test
    void init_withInvalidBase64_shouldThrow() {
        String secret = Base64.getEncoder().encodeToString(
                "this-is-a-test-secret-key-for-jwt!!".getBytes());
        JwtTokenProvider bad = new JwtTokenProvider("!!!not-valid-base64!!!", 3600_000L);
        assertThatThrownBy(bad::init).isInstanceOf(IllegalArgumentException.class);
    }
}
