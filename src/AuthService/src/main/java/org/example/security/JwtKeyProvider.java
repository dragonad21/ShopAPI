package org.example.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JwtKeyProvider {

    private final String activeKid;
    private final RSAPrivateKey privateKey;
    private final Map<String, RSAPublicKey> publicKeys;

    public JwtKeyProvider(
            @Value("${jwt.access.private-key}") String privateKeyValue,
            @Value("${jwt.access.retired-public-keys:}") String retiredPublicKeysValue
    ) {
        this.privateKey = parsePrivateKey(privateKeyValue);
        RSAPublicKey activePublicKey = derivePublicKey(privateKey);
        this.activeKid = computeKid(activePublicKey);

        Map<String, RSAPublicKey> keys = new LinkedHashMap<>();
        keys.put(activeKid, activePublicKey);

        if (retiredPublicKeysValue != null && !retiredPublicKeysValue.isBlank()) {
            for (String raw : retiredPublicKeysValue.split(",")) {
                if (raw.isBlank()) {
                    continue;
                }
                RSAPublicKey retired = parsePublicKey(raw);
                keys.putIfAbsent(computeKid(retired), retired);
            }
        }
        this.publicKeys = Collections.unmodifiableMap(keys);
    }

    public String getActiveKid() {
        return activeKid;
    }

    public RSAPrivateKey getPrivateKey() {
        return privateKey;
    }

    public RSAPublicKey getPublicKey(String kid) {
        if (kid == null) {
            return null;
        }
        return publicKeys.get(kid);
    }

    public Map<String, RSAPublicKey> getAllPublicKeys() {
        return publicKeys;
    }

    private static String computeKid(RSAPublicKey publicKey) {
        try {
            return new RSAKey.Builder(publicKey).keyIDFromThumbprint().build().getKeyID();
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to compute key id (thumbprint)", e);
        }
    }

    private static RSAPrivateKey parsePrivateKey(String value) {
        try {
            byte[] der = decodeKeyMaterial(value);
            return (RSAPrivateKey) KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Invalid jwt.access.private-key: expected RSA PKCS#8 key", e);
        }
    }

    private static RSAPublicKey parsePublicKey(String value) {
        try {
            byte[] der = decodeKeyMaterial(value);
            return (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(der));
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Invalid retired public key: expected RSA X.509 key", e);
        }
    }

    private static RSAPublicKey derivePublicKey(RSAPrivateKey privateKey) {
        try {
            if (privateKey instanceof RSAPrivateCrtKey crt) {
                RSAPublicKeySpec spec = new RSAPublicKeySpec(crt.getModulus(), crt.getPublicExponent());
                return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
            }
            throw new IllegalStateException("jwt.access.private-key must be an RSA CRT (PKCS#8) key");
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Failed to derive RSA public key", e);
        }
    }

    private static byte[] decodeKeyMaterial(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Key material is empty");
        }
        String normalized = value.trim();
        if (normalized.startsWith("file:")) {
            Path path = Path.of(normalized.substring("file:".length()));
            try {
                normalized = Files.readString(path).trim();
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read key file: " + path, e);
            }
        }
        if (normalized.contains("-----BEGIN")) {
            normalized = normalized
                    .replaceAll("-----BEGIN [^-]+-----", "")
                    .replaceAll("-----END [^-]+-----", "");
        }
        normalized = normalized.replaceAll("\\s+", "");
        try {
            return Base64.getDecoder().decode(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Key material is not valid base64/PEM", e);
        }
    }
}
