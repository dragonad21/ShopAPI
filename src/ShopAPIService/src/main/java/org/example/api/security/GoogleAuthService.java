package org.example.api.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import lombok.RequiredArgsConstructor;
import org.example.api.dto.JwtResponseDto;
import org.example.api.exception.InvalidGoogleTokenException;
import org.example.api.grpc.AuthGrpcClient;
import org.example.auth.grpc.GoogleAuthRequest;
import org.example.auth.grpc.JwtResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final GoogleIdTokenVerifier verifier;
    private final AuthGrpcClient authGrpcClient;

    public JwtResponseDto authenticate(String idToken) {
        GoogleIdToken token;
        try {
            token = verifier.verify(idToken);
        } catch (GeneralSecurityException | IOException e) {
            throw new InvalidGoogleTokenException("Failed to verify Google ID token", e);
        }

        if (token == null) {
            throw new InvalidGoogleTokenException("Invalid Google ID token");
        }

        GoogleIdToken.Payload payload = token.getPayload();

        if (!payload.getEmailVerified()) {
            throw new InvalidGoogleTokenException("Google email is not verified");
        }

        String googleId = payload.getSubject();
        String email = payload.getEmail();
        String name = getStringClaim(payload, "name");
        String surname = getStringClaim(payload, "family_name");
        String picture = getStringClaim(payload, "picture");

        GoogleAuthRequest grpcRequest = GoogleAuthRequest.newBuilder()
                .setGoogleId(googleId)
                .setEmail(email)
                .setName(name)
                .setSurname(surname)
                .setPicture(picture)
                .build();

        JwtResponse grpcResponse = authGrpcClient.authenticateWithGoogle(grpcRequest);

        return new JwtResponseDto(grpcResponse.getAccessToken(), grpcResponse.getRefreshToken());
    }

    private String getStringClaim(GoogleIdToken.Payload payload, String claim) {
        Object value = payload.get(claim);
        return value != null ? value.toString() : "";
    }
}