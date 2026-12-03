package com.mugila.ai_resume_screening_system.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    // =====================================================
    // JWT SECRET KEY
    // =====================================================

    /*
     * IMPORTANT:
     * This is the ONLY JWT secret used by the application.
     * JwtAuthenticationFilter validates tokens through this service,
     * so there is no second secret.
     *
     * The secret is NOT hard-coded any more. Set it with the JWT_SECRET
     * environment variable (or app.jwt.secret). It must be at least
     * 32 characters long for HS256.
     *
     * If nothing is configured, a random secret is generated at startup
     * (fine for development, but everybody is logged out on restart).
     */
    private static final Logger log =
            LoggerFactory.getLogger(JwtService.class);

    private final String secretKey;

    public JwtService(
            @Value("${app.jwt.secret:}") String configuredSecret) {

        if (configuredSecret == null || configuredSecret.isBlank()) {

            byte[] random = new byte[48];
            new SecureRandom().nextBytes(random);
            this.secretKey =
                    Base64.getEncoder().encodeToString(random);

            log.warn("JWT_SECRET is not set. A temporary random secret "
                    + "was generated; logins will be invalidated when "
                    + "the server restarts.");

        } else {

            if (configuredSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
                throw new IllegalStateException(
                        "JWT_SECRET must be at least 32 characters long.");
            }

            this.secretKey = configuredSecret;
        }
    }


    // =====================================================
    // TOKEN EXPIRATION
    // =====================================================

    // Token valid for 24 hours
    private static final long EXPIRATION_TIME =
            1000L * 60 * 60 * 24;


    // =====================================================
    // GET SIGNING KEY
    // =====================================================

    private Key getSigningKey() {

        return Keys.hmacShaKeyFor(
                secretKey.getBytes(StandardCharsets.UTF_8)
        );
    }


    // =====================================================
    // GENERATE JWT TOKEN
    // =====================================================

    public String generateToken(
            String email,
            String role) {

        return Jwts.builder()

                .setSubject(email)

                .claim(
                        "role",
                        role
                )

                .setIssuedAt(
                        new Date()
                )

                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + EXPIRATION_TIME
                        )
                )

                .signWith(
                        getSigningKey(),
                        SignatureAlgorithm.HS256
                )

                .compact();
    }


    // =====================================================
    // EXTRACT EMAIL
    // =====================================================

    public String extractEmail(
            String token) {

        return getClaims(token)
                .getSubject();
    }


    // =====================================================
    // EXTRACT ROLE
    // =====================================================

    public String extractRole(
            String token) {

        return getClaims(token)
                .get("role", String.class);
    }


    // =====================================================
    // GET CLAIMS
    // =====================================================

    public Claims getClaims(
            String token) {

        return Jwts.parserBuilder()

                .setSigningKey(
                        getSigningKey()
                )

                .build()

                .parseClaimsJws(token)

                .getBody();
    }


    // =====================================================
    // CHECK TOKEN
    // =====================================================

    public boolean isTokenValid(
            String token,
            String email) {

        try {

            String tokenEmail =
                    extractEmail(token);

            return tokenEmail != null
                    && tokenEmail.equals(email)
                    && !isTokenExpired(token);

        } catch (Exception e) {

            return false;
        }
    }


    // =====================================================
    // CHECK EXPIRATION
    // =====================================================

    private boolean isTokenExpired(
            String token) {

        Date expiration =
                getClaims(token)
                        .getExpiration();

        return expiration.before(
                new Date()
        );
    }
}