package com.enterprisebanking.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtDecoderValidationTest {
    private static final String ISSUER = "http://127.0.0.1/learning-issuer";
    private static final String AUDIENCE = "banking-api";

    private HttpServer jwksServer;
    private AtomicReference<String> jwks;
    private KeyPair signingKey;
    private JwtDecoder decoder;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        signingKey = generator.generateKeyPair();

        RSAKey publicJwk = new RSAKey.Builder(
                (java.security.interfaces.RSAPublicKey) signingKey.getPublic())
                .keyID("test-key")
                .build();
        jwks = new AtomicReference<>(new JWKSet(publicJwk).toString());

        jwksServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        jwksServer.createContext("/jwks", exchange -> {
            byte[] body = jwks.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        jwksServer.start();

        String jwkSetUri = "http://127.0.0.1:" + jwksServer.getAddress().getPort() + "/jwks";
        OAuth2ResourceServerProperties properties = new OAuth2ResourceServerProperties();
        properties.getJwt().setIssuerUri(ISSUER);
        properties.getJwt().setJwkSetUri(jwkSetUri);
        decoder = new SecurityConfiguration(new SecurityHeadersInterceptor())
                .jwtDecoder(properties, AUDIENCE);
    }

    @AfterEach
    void tearDown() {
        if (jwksServer != null) {
            jwksServer.stop(0);
        }
    }

    @Test
    void acceptsValidSignatureIssuerAudienceAndExpiry() throws Exception {
        assertDoesNotThrow(() -> decoder.decode(token(
                ISSUER, List.of(AUDIENCE), Instant.now().plusSeconds(300))));
    }

    @Test
    void rejectsTokenFromUnexpectedIssuer() throws Exception {
        assertThrows(JwtException.class, () -> decoder.decode(token(
                "http://untrusted-issuer.test", List.of(AUDIENCE),
                Instant.now().plusSeconds(300))));
    }

    @Test
    void rejectsTokenWithoutConfiguredAudience() throws Exception {
        assertThrows(JwtException.class, () -> decoder.decode(token(
                ISSUER, List.of("different-api"), Instant.now().plusSeconds(300))));
    }

    @Test
    void rejectsMalformedToken() {
        assertThrows(JwtException.class, () -> decoder.decode("not-a-jwt"));
    }

    @Test
    void acceptsTokenSignedByNewKeyAfterJwksRotation() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair rotatedKey = generator.generateKeyPair();
        RSAKey rotatedPublicJwk = new RSAKey.Builder(
                (java.security.interfaces.RSAPublicKey) rotatedKey.getPublic())
                .keyID("rotated-key")
                .build();
        jwks.set(new JWKSet(rotatedPublicJwk).toString());

        String rotatedToken = token(
                ISSUER, List.of(AUDIENCE), Instant.now().plusSeconds(300),
                rotatedKey, "rotated-key");

        assertEquals("synthetic-test-subject", decoder.decode(rotatedToken).getSubject());
    }

    @Test
    void rejectsNonCompactToken() {
        assertThrows(JwtException.class, () -> decoder.decode("not-a-compact-jwt"));
    }

    @Test
    void acceptsTokenAfterJwksSigningKeyRotation() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair rotatedKey = generator.generateKeyPair();
        RSAKey rotatedPublicJwk = new RSAKey.Builder(
                (java.security.interfaces.RSAPublicKey) rotatedKey.getPublic())
                .keyID("rotated-key")
                .build();
        jwks.set(new JWKSet(rotatedPublicJwk).toString());

        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(ISSUER)
                .subject("synthetic-rotated-subject")
                .audience(List.of(AUDIENCE))
                .issueTime(Date.from(now.minusSeconds(5)))
                .expirationTime(Date.from(now.plusSeconds(300)))
                .build();
        SignedJWT rotatedJwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("rotated-key").build(),
                claims);
        rotatedJwt.sign(new RSASSASigner(rotatedKey.getPrivate()));

        assertDoesNotThrow(() -> decoder.decode(rotatedJwt.serialize()));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        assertThrows(JwtException.class, () -> decoder.decode(token(
                ISSUER, List.of(AUDIENCE), Instant.now().minusSeconds(60))));
    }

    private String token(String issuer, List<String> audiences, Instant expiresAt)
            throws Exception {
        return token(issuer, audiences, expiresAt, signingKey, "test-key");
    }

    private String token(
            String issuer, List<String> audiences, Instant expiresAt,
            KeyPair keyPair, String keyId) throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("synthetic-test-subject")
                .audience(audiences)
                .issueTime(Date.from(now.minusSeconds(5)))
                .expirationTime(Date.from(expiresAt))
                .build();
        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(keyId).build(),
                claims);
        jwt.sign(new RSASSASigner(keyPair.getPrivate()));
        return jwt.serialize();
    }
}
