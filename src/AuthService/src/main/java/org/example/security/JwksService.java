package org.example.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.example.auth.grpc.JwksResponse;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwksService {

    private final JwtKeyProvider keyProvider;

    public JwksResponse getJwks() {
        List<JWK> keys = new ArrayList<>();
        keyProvider.getAllPublicKeys().entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry::getKey))
                .forEach(entry -> keys.add(toJwk(entry.getKey(), entry.getValue())));

        String jwksJson = new JWKSet(keys).toString();
        return JwksResponse.newBuilder()
                .setJwksJson(jwksJson)
                .setVersion(DigestUtils.sha256Hex(jwksJson))
                .build();
    }

    private static JWK toJwk(String kid, RSAPublicKey publicKey) {
        return new RSAKey.Builder(publicKey)
                .keyID(kid)
                .algorithm(JWSAlgorithm.RS256)
                .keyUse(KeyUse.SIGNATURE)
                .build();
    }
}
