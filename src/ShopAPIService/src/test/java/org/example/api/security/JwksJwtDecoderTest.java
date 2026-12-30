package org.example.api.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import io.grpc.Status;
import org.example.api.grpc.AuthGrpcClient;
import org.example.auth.grpc.JwksResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwksJwtDecoderTest {

    private static KeyPair firstPair;
    private static KeyPair secondPair;
    private static RSAKey firstKey;
    private static RSAKey secondKey;

    private AuthGrpcClient authGrpcClient;
    private JwtDecoder decoder;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        firstPair = generator.generateKeyPair();
        secondPair = generator.generateKeyPair();
        firstKey = toJwk(firstPair, "kid-1");
        secondKey = toJwk(secondPair, "kid-2");
    }

    private static RSAKey toJwk(KeyPair pair, String kid) {
        return new RSAKey.Builder((RSAPublicKey) pair.getPublic())
                .keyID(kid)
                .algorithm(JWSAlgorithm.RS256)
                .keyUse(KeyUse.SIGNATURE)
                .build();
    }

    @BeforeEach
    void setUp() {
        authGrpcClient = mock(AuthGrpcClient.class);
        when(authGrpcClient.getJwks(any(Duration.class)))
                .thenReturn(jwksResponse(firstKey));
        decoder = decoder(Duration.ofMinutes(10), Duration.ofSeconds(30));
    }

    private JwtDecoder decoder(Duration cacheTtl, Duration minRefreshInterval) {
        JwksCache cache = new JwksCache(authGrpcClient, cacheTtl, minRefreshInterval, Duration.ofSeconds(2));
        return new JwtDecoderConfig().jwtDecoder(cache, "auth-service");
    }

    private static JwksResponse jwksResponse(RSAKey... keys) {
        JWKSet set = new JWKSet(List.of(keys));
        return JwksResponse.newBuilder()
                .setJwksJson(set.toString())
                .setVersion("v-" + keys.length)
                .build();
    }

    private static String token(KeyPair pair, String kid, String issuer, Instant expiresAt) throws Exception {
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(kid).build();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("user-1")
                .claim("email", "user@example.com")
                .issueTime(Date.from(Instant.now().minusSeconds(60)))
                .expirationTime(Date.from(expiresAt))
                .build();
        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) pair.getPrivate()));
        return jwt.serialize();
    }

    private static String validToken(KeyPair pair, String kid) throws Exception {
        return token(pair, kid, "auth-service", Instant.now().plusSeconds(3600));
    }

    @Test
    void validToken_isDecodedLocallyAndKeysAreCached() throws Exception {
        Jwt jwt = decoder.decode(validToken(firstPair, "kid-1"));
        assertEquals("user-1", jwt.getSubject());
        assertEquals("user@example.com", jwt.getClaimAsString("email"));

        decoder.decode(validToken(firstPair, "kid-1"));
        verify(authGrpcClient, times(1)).getJwks(any(Duration.class));
    }

    @Test
    void expiredToken_isRejected() throws Exception {
        String token = token(firstPair, "kid-1", "auth-service", Instant.now().minusSeconds(3600));
        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void wrongIssuer_isRejected() throws Exception {
        String token = token(firstPair, "kid-1", "another-service", Instant.now().plusSeconds(3600));
        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void tamperedToken_isRejected() throws Exception {
        String token = validToken(firstPair, "kid-1");
        String tampered = token.substring(0, token.length() - 4) + "AAAA";
        assertThrows(JwtException.class, () -> decoder.decode(tampered));
    }

    @Test
    void hs256Token_isRejectedWithoutLoadingJwks() throws Exception {
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256).keyID("kid-1").build();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer("auth-service")
                .subject("user-1")
                .expirationTime(Date.from(Instant.now().plusSeconds(3600)))
                .build();
        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(new MACSigner("0123456789abcdef0123456789abcdef"));
        String token = jwt.serialize();

        assertThrows(JwtException.class, () -> decoder.decode(token));
        verify(authGrpcClient, never()).getJwks(any(Duration.class));
    }

    @Test
    void unknownKid_refreshesJwksThenRespectsCooldown() throws Exception {
        decoder.decode(validToken(firstPair, "kid-1"));
        verify(authGrpcClient, times(1)).getJwks(any(Duration.class));

        when(authGrpcClient.getJwks(any(Duration.class))).thenReturn(jwksResponse(firstKey, secondKey));
        Jwt decoded = decoder.decode(validToken(secondPair, "kid-2"));
        assertEquals("user-1", decoded.getSubject());
        verify(authGrpcClient, times(2)).getJwks(any(Duration.class));

        // Неизвестный kid в пределах cooldown не должен ходить в AuthService
        String unknownKidToken = validToken(secondPair, "kid-unknown");
        assertThrows(JwtException.class, () -> decoder.decode(unknownKidToken));
        verify(authGrpcClient, times(2)).getJwks(any(Duration.class));
    }

    @Test
    void staleCache_isUsedWhenAuthServiceIsUnavailable() throws Exception {
        decoder = decoder(Duration.ZERO, Duration.ZERO);
        decoder.decode(validToken(firstPair, "kid-1"));
        verify(authGrpcClient, times(1)).getJwks(any(Duration.class));

        when(authGrpcClient.getJwks(any(Duration.class)))
                .thenThrow(Status.UNAVAILABLE.withDescription("down").asRuntimeException());

        Jwt decoded = decoder.decode(validToken(firstPair, "kid-1"));
        assertEquals("user-1", decoded.getSubject());
        verify(authGrpcClient, times(2)).getJwks(any(Duration.class));
    }

    @Test
    void tokenIsRejectedWhenJwksUnavailableAndCacheIsEmpty() throws Exception {
        when(authGrpcClient.getJwks(any(Duration.class)))
                .thenThrow(Status.UNAVAILABLE.withDescription("down").asRuntimeException());

        assertThrows(JwtException.class, () -> decoder.decode(validToken(firstPair, "kid-1")));
    }
}
