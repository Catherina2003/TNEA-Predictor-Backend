package com.tnea.util;

import com.tnea.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Handles all JWT operations using jjwt 0.12.x API.
 * Token carries: subject = user email, claim "id" = user id.
 * Secret is pulled from AppProperties (app.jwt.secret in application.properties).
 */
@Component
public class JwtUtil {

    @Autowired
    private AppProperties appProperties;

    // ── Key ────────────────────────────────────────────────────────────────

    private SecretKey signingKey() {
        byte[] keyBytes = appProperties.getJwt().getSecret().getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // ── Generate ───────────────────────────────────────────────────────────

    public String generateToken(String email, Integer userId) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .claim("id", userId)
                .issuedAt(new Date(now))
                .expiration(new Date(now + appProperties.getJwt().getExpirationMs()))
                .signWith(signingKey())
                .compact();
    }

    // ── Validate ───────────────────────────────────────────────────────────

    /**
     * Returns true if the token is structurally valid and not expired.
     * Does NOT check DB — revocation is handled by email_verified flag.
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ── Extract ────────────────────────────────────────────────────────────

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public Integer extractUserId(String token) {
        return parseClaims(token).get("id", Integer.class);
    }

    // ── Internal ───────────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}