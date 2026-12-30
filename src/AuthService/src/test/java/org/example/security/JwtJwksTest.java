package org.example.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.SignedJWT;
import io.jsonwebtoken.Claims;
import org.example.auth.grpc.JwksResponse;
import org.example.datasource.entity.UserEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtJwksTest {

    private static KeyPair activePair;
    private static KeyPair retiredPair;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        activePair = generator.generateKeyPair();
        retiredPair = generator.generateKeyPair();
    }

    private static String b64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static JwtKeyProvider keyProvider(boolean withRetired) {
        String privateKey = b64(activePair.getPrivate().getEncoded());
        String retired = withRetired ? b64(retiredPair.getPublic().getEncoded()) : "";
        return new JwtKeyProvider(privateKey, retired);
    }

    private static JwtProvider jwtProvider(JwtKeyProvider keyProvider) {
        return new JwtProvider(
                keyProvider,
                "refresh-secret-at-least-32-bytes-long!!",
                "auth-service",
                900_000L,
                604_800_000L
        );
    }

    private static UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setEmail("user@example.com");
        return user;
    }

    @Test
    void accessToken_isSignedWithRs256AndKid() throws Exception {
        JwtKeyProvider keys = keyProvider(false);
        JwtProvider provider = jwtProvider(keys);

        String token = provider.generateAccessToken(user());
        SignedJWT parsed = SignedJWT.parse(token);

        assertEquals(JWSAlgorithm.RS256, parsed.getHeader().getAlgorithm());
        assertEquals(keys.getActiveKid(), parsed.getHeader().getKeyID());

        Claims claims = provider.getAccessClaims(token);
        assertEquals("auth-service", claims.getIssuer());
        assertEquals("user@example.com", claims.get("email"));
        assertTrue(provider.validateAccessToken(token));
    }

    @Test
    void accessToken_withTamperedSignature_isRejected() {
        JwtProvider provider = jwtProvider(keyProvider(false));
        String token = provider.generateAccessToken(user());
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertFalse(provider.validateAccessToken(tampered));
    }

    @Test
    void jwks_containsOnlyPublicKeysAndRetiredKeys() throws Exception {
        JwtKeyProvider keys = keyProvider(true);
        JwksService jwksService = new JwksService(keys);

        JwksResponse response = jwksService.getJwks();
        JWKSet jwkSet = JWKSet.parse(response.getJwksJson());

        assertEquals(2, jwkSet.getKeys().size());
        assertFalse(response.getVersion().isBlank());
        assertTrue(response.getJwksJson().contains(keys.getActiveKid()));

        for (var jwk : jwkSet.getKeys()) {
            assertInstanceOf(RSAKey.class, jwk);
            RSAKey rsaKey = (RSAKey) jwk;
            assertNull(rsaKey.getPrivateExponent(), "JWKS must not contain private key material");
            assertEquals(JWSAlgorithm.RS256, rsaKey.getAlgorithm());
            assertEquals("sig", rsaKey.getKeyUse().identifier());
        }

        String retiredKid = keys.getAllPublicKeys().keySet().stream()
                .filter(kid -> !kid.equals(keys.getActiveKid()))
                .findFirst()
                .orElseThrow();
        assertNotNull(jwkSet.getKeyByKeyId(retiredKid));
        assertNotNull(jwkSet.getKeyByKeyId(keys.getActiveKid()));
    }

    @Test
    void privateKey_canBeLoadedFromFile(@TempDir Path tempDir) throws Exception {
        Path keyFile = tempDir.resolve("jwt-access-private.pem");
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + b64(activePair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";
        Files.writeString(keyFile, pem);

        JwtKeyProvider keys = new JwtKeyProvider("file:" + keyFile, "");
        JwtProvider provider = jwtProvider(keys);

        assertTrue(provider.validateAccessToken(provider.generateAccessToken(user())));
    }

    @Test
    void refreshToken_staysHmacAndSeparateFromAccessKey() {
        JwtProvider provider = jwtProvider(keyProvider(false));
        String refresh = provider.generateRefreshToken(user());

        assertTrue(provider.validateRefreshToken(refresh));
        assertFalse(provider.validateAccessToken(refresh));
    }
}
