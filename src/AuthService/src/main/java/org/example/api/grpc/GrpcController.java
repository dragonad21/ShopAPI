package org.example.api.grpc;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.auth.grpc.*;
import org.example.domain.service.AuthService;
import org.example.security.JwksService;

@GrpcService
@AllArgsConstructor
public class GrpcController extends AuthGrpc.AuthImplBase {

    private final AuthService authService;
    private final JwksService jwksService;

    @Override
    public void register(RegisterRequest request, StreamObserver<JwtResponse> responseObserver) {
        JwtResponse response = authService.register(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void authenticate(AuthRequest request, StreamObserver<JwtResponse> responseObserver) {
        JwtResponse response = authService.authenticate(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void authenticateWithGoogle(GoogleAuthRequest request, StreamObserver<JwtResponse> responseObserver) {
        JwtResponse response = authService.authenticateWithGoogle(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getJwks(JwksRequest request, StreamObserver<JwksResponse> responseObserver) {
        JwksResponse response = jwksService.getJwks();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void refreshAccessToken(TokenRequest request, StreamObserver<JwtResponse> responseObserver) {
        JwtResponse response = authService.refreshAccessToken(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void changePassword(ChangePasswordRequest request, StreamObserver<Empty> responseObserver) {
        Empty response = authService.changePassword(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void resetPassword(ResetPasswordRequest request, StreamObserver<Empty> responseObserver) {
        Empty response = authService.resetPassword(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void confirmResetPassword(ConfirmResetPasswordRequest request, StreamObserver<Empty> responseObserver) {
        Empty response = authService.confirmResetPassword(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}