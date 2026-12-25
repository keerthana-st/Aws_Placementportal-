package com.placementportal.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private String base64Secret;
    private UserDetails student;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        byte[] keyBytes = new byte[32];
        for (int i = 0; i < keyBytes.length; i++) keyBytes[i] = (byte) (i + 1);
        base64Secret = Base64.getEncoder().encodeToString(keyBytes);

        ReflectionTestUtils.setField(jwtService, "secretKey", base64Secret);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 60_000L);

        student = User.builder()
                .username("alice@college.edu")
                .password("encoded")
                .authorities("ROLE_STUDENT")
                .build();
    }

    @Test
    void generateAndValidateToken_succeedsForMatchingUser() {
        String token = jwtService.generateToken(student);
        assertNotNull(token);
        assertEquals("alice@college.edu", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, student));
    }

    @Test
    void isTokenValid_returnsFalseForDifferentUser() {
        String token = jwtService.generateToken(student);
        UserDetails other = User.builder()
                .username("bob@college.edu")
                .password("encoded")
                .authorities("ROLE_STUDENT")
                .build();
        assertFalse(jwtService.isTokenValid(token, other));
    }

    @Test
    void extractUsername_throwsForTamperedToken() {
        String token = jwtService.generateToken(student);
        String tampered = token.substring(0, token.length() - 2) + "XX";
        assertThrows(JwtException.class, () -> jwtService.extractUsername(tampered));
    }

    @Test
    void extractUsername_throwsForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String expired = jwtService.generateToken(student);
        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(expired));
    }
}
