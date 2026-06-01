package com.selfmade.nexus.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * Stateless JWT token provider using HMAC-SHA256.
 *
 * <p>Access tokens are short-lived (1h). Refresh tokens are long-lived (7d)
 * and stored in Redis, enabling server-side revocation without a DB hit on
 * every request.
 *
 * <p>The JWT secret MUST be a Base64-encoded string of at least 256 bits.
 * Generate one with: openssl rand -base64 32
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenMs;
    private final long refreshTokenMs;

    public JwtTokenProvider(
            @Value("${nexus.jwt.secret}") String secret,
            @Value("${nexus.jwt.access-token-ms:3600000}") long accessTokenMs,
            @Value("${nexus.jwt.refresh-token-ms:604800000}") long refreshTokenMs) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTokenMs = accessTokenMs;
        this.refreshTokenMs = refreshTokenMs;
    }

    public String generateAccessToken(String subject, Map<String, Object> extraClaims) {
        return buildToken(subject, extraClaims, accessTokenMs);
    }

    public String generateRefreshToken(String subject) {
        return buildToken(subject, Map.of("type", "refresh"), refreshTokenMs);
    }

    private String buildToken(String subject, Map<String, Object> claims, long ttlMs) {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMs))
                .signWith(secretKey)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Returns false if the token is expired, malformed, or has an invalid signature. */
    public boolean isValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getSubject(String token) {
        return parseToken(token).getSubject();
    }

    public long getAccessTokenMs() {
        return accessTokenMs;
    }
}
