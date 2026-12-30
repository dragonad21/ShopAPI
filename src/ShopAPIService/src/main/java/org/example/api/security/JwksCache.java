package org.example.api.security;

import com.nimbusds.jose.jwk.JWKSet;
import lombok.extern.slf4j.Slf4j;
import org.example.api.grpc.AuthGrpcClient;
import org.example.auth.grpc.JwksResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class JwksCache {

    private record Snapshot(JWKSet keys, String version, Instant fetchedAt) {}

    private final AuthGrpcClient authGrpcClient;
    private final Duration cacheTtl;
    private final Duration minRefreshInterval;
    private final Duration grpcTimeout;
    private final ReentrantLock refreshLock = new ReentrantLock();

    private volatile Snapshot snapshot;
    private volatile Instant lastAttemptAt;
    private volatile Instant lastKidMissRefreshAt;

    public JwksCache(
            AuthGrpcClient authGrpcClient,
            @Value("${jwt.jwks.cache-ttl:PT10M}") Duration cacheTtl,
            @Value("${jwt.jwks.min-refresh-interval:PT30S}") Duration minRefreshInterval,
            @Value("${jwt.jwks.grpc-timeout:PT2S}") Duration grpcTimeout
    ) {
        this.authGrpcClient = authGrpcClient;
        this.cacheTtl = cacheTtl;
        this.minRefreshInterval = minRefreshInterval;
        this.grpcTimeout = grpcTimeout;
    }

    public JWKSet getJwkSet() {
        Snapshot current = snapshot;
        if (current != null && !isExpired(current)) {
            return current.keys();
        }
        try {
            return refresh(false).keys();
        } catch (RuntimeException e) {
            if (current != null) {
                log.warn("Failed to refresh JWKS from auth-service, using stale cached keys (fetchedAt={}): {}",
                        current.fetchedAt(), e.getMessage());
                return current.keys();
            }
            throw e;
        }
    }

    public JWKSet refreshOnKidMiss() {
        return refresh(true).keys();
    }

    private Snapshot refresh(boolean kidMiss) {
        refreshLock.lock();
        try {
            Instant now = Instant.now();
            if (kidMiss) {
                if (lastKidMissRefreshAt != null
                        && Duration.between(lastKidMissRefreshAt, now).compareTo(minRefreshInterval) < 0) {
                    if (snapshot != null) {
                        return snapshot;
                    }
                    throw new IllegalStateException("JWKS unavailable: refresh cooldown is active");
                }
                lastKidMissRefreshAt = now;
            } else if (lastAttemptAt != null
                    && Duration.between(lastAttemptAt, now).compareTo(minRefreshInterval) < 0) {
                if (snapshot != null) {
                    return snapshot;
                }
                throw new IllegalStateException("JWKS unavailable: refresh cooldown is active");
            }

            lastAttemptAt = now;
            JwksResponse response = authGrpcClient.getJwks(grpcTimeout);

            JWKSet keys;
            try {
                keys = JWKSet.parse(response.getJwksJson());
            } catch (ParseException e) {
                throw new IllegalStateException("Failed to parse JWKS from auth-service", e);
            }
            if (keys.getKeys().isEmpty()) {
                throw new IllegalStateException("Auth-service returned empty JWKS");
            }

            Snapshot fresh = new Snapshot(keys, response.getVersion(), Instant.now());
            snapshot = fresh;
            log.info("Loaded JWKS from auth-service: keys={}, version={}",
                    keys.getKeys().size(), response.getVersion());
            return fresh;
        } finally {
            refreshLock.unlock();
        }
    }

    private boolean isExpired(Snapshot current) {
        return Duration.between(current.fetchedAt(), Instant.now()).compareTo(cacheTtl) >= 0;
    }
}
