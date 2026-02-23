package com.ecommerce.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class responsible for:
 *  1. Generating JWT tokens on login
 *  2. Extracting claims (email, role) from a token
 *  3. Validating a token (signature + expiry)
 */
@Component
public class JwtUtil {

    // Loaded from application.properties — must be at least 32 characters
    @Value("${jwt.secret}")
    private String jwtSecret;

    // Token validity in milliseconds — default 24 hours
    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    // ─── Token Generation ──────────────────────────────────────────────────────

    /**
     * Generates a signed JWT containing the user's email, role, and userId.
     * Called once on successful login.
     */
    public String generateToken(String email, String role, Long userId) {
        return Jwts.builder()
            .subject(email)                              // "sub" claim = email
            .claim("role", role)                         // custom claim for role
            .claim("userId", userId)                     // custom claim for userId
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(getSigningKey())
            .compact();
    }

    // ─── Token Parsing ─────────────────────────────────────────────────────────

    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    public Long extractUserId(String token) {
        return getClaims(token).get("userId", Long.class);
    }

    // ─── Token Validation ──────────────────────────────────────────────────────

    /**
     * Returns true if the token is signed correctly and not expired.
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ─── Internal ──────────────────────────────────────────────────────────────

    private Claims getClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private SecretKey getSigningKey() {
        // HMAC-SHA256 key derived from the secret string in application.properties
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
