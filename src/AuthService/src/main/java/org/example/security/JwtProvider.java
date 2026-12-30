package org.example.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import org.example.datasource.entity.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;

@Component
public class JwtProvider {
    private final JwtKeyProvider keyProvider;
    private final SecretKey refreshKey;
    private final String issuer;
    private final long accessExpiration;
    private final long refreshExpiration;

    public JwtProvider(
            JwtKeyProvider keyProvider,
            @Value("${jwt.secret.refresh}") String refreshSecret,
            @Value("${jwt.issuer:auth-service}") String issuer,
            @Value("${jwt.access.expiration}") long accessExpiration,
            @Value("${jwt.refresh.expiration}") long refreshExpiration
    ) {
        this.keyProvider = keyProvider;
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer;
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateAccessToken(UserEntity user) {
        return Jwts.builder()
                .header()
                    .keyId(keyProvider.getActiveKid())
                    .and()
                .issuer(issuer)
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpiration))
                .signWith(keyProvider.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    public String generateRefreshToken(UserEntity user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(refreshKey)
                .compact();
    }

    public boolean validateAccessToken(String token) {
        try {
            getAccessClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean validateRefreshToken(String token) {
        try {
            getRefreshClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims getAccessClaims(String token) {
        return Jwts.parser()
                .keyLocator(header -> resolveAccessVerificationKey(header))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Key resolveAccessVerificationKey(io.jsonwebtoken.Header header) {
        if (!(header instanceof JwsHeader jwsHeader)) {
            throw new UnsupportedJwtException("Access token must be a signed JWS");
        }
        if (!Jwts.SIG.RS256.getId().equals(jwsHeader.getAlgorithm())) {
            throw new UnsupportedJwtException("Unsupported access token algorithm: " + jwsHeader.getAlgorithm());
        }
        String kid = jwsHeader.getKeyId();
        if (kid == null || kid.isBlank()) {
            throw new UnsupportedJwtException("Access token is missing kid header");
        }
        RSAPublicKey publicKey = keyProvider.getPublicKey(kid);
        if (publicKey == null) {
            throw new UnsupportedJwtException("Unknown kid: " + kid);
        }
        return publicKey;
    }

    public Claims getRefreshClaims(String token) {
        return Jwts.parser()
                .verifyWith(refreshKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
