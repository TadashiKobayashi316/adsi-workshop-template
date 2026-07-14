package com.example.attendance.auth;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        String secret = "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm";
        jwtUtil = new JwtUtil(secret, 3600000L);
    }

    @Test
    @DisplayName("トークン生成 → 検証成功")
    void generateToken_validToken_isValid() {
        String token = jwtUtil.generateToken(1L, "test@example.com", "EMPLOYEE");

        assertThat(jwtUtil.isValid(token)).isTrue();
    }

    @Test
    @DisplayName("トークンからクレームを取得できる")
    void parseToken_validToken_returnsClaims() {
        String token = jwtUtil.generateToken(1L, "test@example.com", "ADMIN");

        Claims claims = jwtUtil.parseToken(token);

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("email", String.class)).isEqualTo("test@example.com");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("改ざんされたトークン → 無効")
    void isValid_tamperedToken_returnsFalse() {
        String token = jwtUtil.generateToken(1L, "test@example.com", "EMPLOYEE");
        String tampered = token + "x";

        assertThat(jwtUtil.isValid(tampered)).isFalse();
    }

    @Test
    @DisplayName("期限切れトークン → 無効")
    void isValid_expiredToken_returnsFalse() {
        JwtUtil shortLivedJwt = new JwtUtil(
                "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm", -1000L);
        String token = shortLivedJwt.generateToken(1L, "test@example.com", "EMPLOYEE");

        assertThat(jwtUtil.isValid(token)).isFalse();
    }

    @Test
    @DisplayName("null トークン → 無効")
    void isValid_nullToken_returnsFalse() {
        assertThat(jwtUtil.isValid(null)).isFalse();
    }
}
