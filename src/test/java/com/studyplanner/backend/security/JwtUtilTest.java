package com.studyplanner.backend.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil(
            "TestSecretKeyForUnitTestsOnly1234567890ABCDEF", 60000);

    @Test
    void generatedTokenContainsEmail() {
        String token = jwtUtil.generateToken("milano@gmail.com");

        assertEquals("milano@gmail.com", jwtUtil.extractEmail(token));
    }

    @Test
    void validTokenIsAccepted() {
        String token = jwtUtil.generateToken("milano@gmail.com");

        assertTrue(jwtUtil.isValid(token));
    }

    @Test
    void randomTextIsRejected() {
        assertFalse(jwtUtil.isValid("this-is-not-a-token"));
    }
}