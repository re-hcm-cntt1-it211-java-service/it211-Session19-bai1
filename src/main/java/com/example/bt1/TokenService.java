package com.example.bt1;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import javax.crypto.SecretKey;

public class TokenService {
    static final Duration ACCESS_TOKEN_TTL = Duration.ofMillis(TimeUnit.MINUTES.toMillis(15));
    private static final String SECRET_KEY = "superSecretKey-superSecretKey-123456";

    private final Clock clock;
    private final SecretKey signingKey;

    public TokenService() {
        this(Clock.systemUTC());
    }

    public TokenService(Clock clock) {
        this.clock = clock;
        this.signingKey = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        Instant now = clock.instant();
        Instant expiry = now.plus(ACCESS_TOKEN_TTL);
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        return validateToken(token, clock.instant());
    }

    public boolean validateToken(String token, Instant validationTime) {
        try {
            readClaims(token, validationTime);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    public Instant readExpiration(String token) {
        return readClaims(token, clock.instant()).getExpiration().toInstant();
    }

    public Claims readClaims(String token) {
        return readClaims(token, clock.instant());
    }

    public Claims readClaims(String token, Instant validationTime) {
        return Jwts.parser()
                .clock(() -> Date.from(validationTime))
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
