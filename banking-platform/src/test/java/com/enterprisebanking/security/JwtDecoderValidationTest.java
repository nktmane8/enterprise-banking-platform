package com.enterprisebanking.security;

import com.sun.net.httpserver.HttpServer;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtDecoderValidationTest {
    private static final String ISSUER = "https://issuer.test";
    private static final String AUDIENCE = "banking-api";

    private HttpServer jwksServer;
    private RSAKey signingKey;
    private JwtDecoder decoder;

    @BeforeEach
    void startTrustedJwksEndpoint() throws Exception {
        signingKey = new RSAKeyGenerator(2048).keyID("banking-test-key").generate();
        String jwks = new JWKSet(signingKey.toPublicJWK()).toString();
        jwksServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        jwksServer.createContext("/.well-known/jwks.json", exchange -> {
            byte[] body = jwks.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        jwksServer.start();

        OAuth2ResourceServerProperties properties = new OAuth2ResourceServerProperties();
        properties.getJwt().setIssuerUri(ISSUER);
        properties.getJwt().setJwkSetUri("http://127.0.0.1:"
                + jwksServer.getAddress().getPort() + "/.well-known/jwks.json");
        decoder = new SecurityConfiguration(new SecurityHeadersInterceptor())
                .jwtDecoder(properties, AUDIENCE);
    }

    @AfterEach
    void stopJwksEndpoint() {
        if (jwksServer != null) {
            jwksServer.stop(0);
        }
    }

    @Test
    void acceptsValidSignatureIssuerAudienceAndExpiry() throws Exception {
        Jwt decoded = decoder.decode(token(ISSUER, AUDIENCE, Instant.now().plusSeconds(300)));
        assertEquals(ISSUER, decoded.getIssuer().toString());
        assertEquals(List.of(AUDIENCE), decoded.getAudience());
    }

    @Test
    void rejectsTokenFromUnexpectedIssuer() throws Exception {
        assertThrows(JwtException.class,
                () -> decoder.decode(token("https://untrusted.test", AUDIENCE,
                        Instant.now().plusSeconds(300))));
    }

    @Test
    void rejectsTokenWithoutRequiredAudience() throws Exception {
        assertThrows(JwtException.class,
                () -> decoder.decode(token(ISSUER, "different-api",
                        Instant.now().plusSeconds(300))));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        assertThrows(JwtException.class,
                () -> decoder.decode(token(ISSUER, AUDIENCE, Instant.now().minusSeconds(300))));
    }

    private String token(String issuer, String audience, Instant expiresAt) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("synthetic-customer")
                .audience(audience)
                .issueTime(new Date())
                .expirationTime(Date.from(expiresAt))
                .build();
        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .keyID(signingKey.getKeyID())
                        .build(),
                claims);
        jwt.sign(new RSASSASigner(signingKey));
        return jwt.serialize();
    }
}
