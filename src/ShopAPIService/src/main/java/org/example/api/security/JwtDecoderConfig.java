package org.example.api.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.KeySourceException;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;
import java.util.Set;

@Configuration
public class JwtDecoderConfig {

    @Bean
    public JwtDecoder jwtDecoder(JwksCache jwksCache, @Value("${jwt.issuer:auth-service}") String issuer) {

        JWKSource<SecurityContext> jwkSource = (jwkSelector, context) -> {
            try {
                JWKSet keys = jwksCache.getJwkSet();
                List<JWK> matches = jwkSelector.select(keys);
                if (matches.isEmpty() && hasKeyId(jwkSelector)) {
                    keys = jwksCache.refreshOnKidMiss();
                    matches = jwkSelector.select(keys);
                }
                return matches;
            } catch (RuntimeException e) {
                throw new KeySourceException("Failed to load JWKS: " + e.getMessage(), e);
            }
        };

        DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource));

        NimbusJwtDecoder decoder = new NimbusJwtDecoder(processor);
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }

    private static boolean hasKeyId(JWKSelector jwkSelector) {
        JWKMatcher matcher = jwkSelector.getMatcher();
        Set<String> keyIds = matcher.getKeyIDs();
        return keyIds != null && !keyIds.isEmpty();
    }
}
