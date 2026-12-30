package org.example.domain.service;

import org.example.auth.grpc.*;

public interface AuthService {
    JwtResponse register(RegisterRequest request);
    JwtResponse authenticate(AuthRequest request);
    JwtResponse authenticateWithGoogle(GoogleAuthRequest request);
    JwtResponse refreshAccessToken(TokenRequest request);
    Empty changePassword(ChangePasswordRequest request);
    Empty resetPassword(ResetPasswordRequest request);
    Empty confirmResetPassword(ConfirmResetPasswordRequest request);
}