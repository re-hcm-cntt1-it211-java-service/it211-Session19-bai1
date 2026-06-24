package com.example.bt1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TokenServiceTest {

    @Test
    void accessTokenPhaiSongDung15Phut() {
        Instant fixedNow = Instant.parse("2026-06-23T00:00:00Z");
        TokenService tokenService = new TokenService(Clock.fixed(fixedNow, ZoneOffset.UTC));

        String token = tokenService.generateAccessToken("student");
        Instant expiration = tokenService.readExpiration(token);

        assertEquals(Duration.ofMinutes(15), Duration.between(fixedNow, expiration));
        assertTrue(tokenService.validateToken(token, fixedNow.plus(Duration.ofMinutes(14)).plusSeconds(59)));
        assertFalse(tokenService.validateToken(token, fixedNow.plus(Duration.ofMinutes(15)).plusSeconds(1)));
    }
}
