package org.example.api.grpc;

import org.example.auth.grpc.Empty;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.auth.grpc.*;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
public class AuthGrpcClient {

    @GrpcClient("auth-service")
    private AuthGrpc.AuthBlockingStub authStub;

    public JwtResponse register(RegisterRequest request) {
        return authStub.register(request);
    }

    public JwtResponse authenticate(AuthRequest request) {
        return authStub.authenticate(request);
    }

    public JwtResponse authenticateWithGoogle(GoogleAuthRequest request) {
        return authStub.authenticateWithGoogle(request);
    }

    public JwksResponse getJwks(Duration timeout) {
        return authStub
                .withDeadlineAfter(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .getJwks(JwksRequest.getDefaultInstance());
    }

    public JwtResponse refreshAccessToken(TokenRequest request) {
        return authStub.refreshAccessToken(request);
    }

    public Empty changePassword(ChangePasswordRequest request) {
        return authStub.changePassword(request);
    }

    public Empty resetPassword(ResetPasswordRequest request) {
        return authStub.resetPassword(request);
    }

    public Empty confirmResetPassword(ConfirmResetPasswordRequest request) {
        return authStub.confirmResetPassword(request);
    }
}
