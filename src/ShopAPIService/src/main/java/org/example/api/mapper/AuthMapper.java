package org.example.api.mapper;

import org.example.api.dto.*;
import org.example.auth.grpc.*;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    // DTO -> gRPC (Register)
    public RegisterRequest toGrpcRequest(RegisterRequestDto dto) {
        return RegisterRequest.newBuilder()
                .setEmail(dto.email())
                .setPassword(dto.password())
                .setName(dto.name())
                .setSurname(dto.surname())
                .setPhone(dto.phone())
                .build();
    }

    // DTO -> gRPC (Auth)
    public AuthRequest toGrpcRequest(AuthRequestDto dto) {
        return AuthRequest.newBuilder()
                .setEmail(dto.email())
                .setPassword(dto.password())
                .build();
    }

    // DTO -> gRPC (ChangePassword)
    public ChangePasswordRequest toGrpcRequest(String userId, ChangePasswordRequestDto dto) {
        return ChangePasswordRequest.newBuilder()
                .setUserId(userId)
                .setOldPassword(dto.oldPassword())
                .setNewPassword(dto.newPassword())
                .build();
    }

    // DTO -> gRPC (ResetPassword)
    public ResetPasswordRequest toGrpcRequest(ResetPasswordRequestDto dto) {
        return ResetPasswordRequest.newBuilder()
                .setEmail(dto.email())
                .build();
    }

    // DTO -> gRPC (ConfirmResetPassword)
    public ConfirmResetPasswordRequest toGrpcRequest(ConfirmResetPasswordRequestDto dto) {
        return ConfirmResetPasswordRequest.newBuilder()
                .setResetCode(dto.resetCode())
                .setNewPassword(dto.newPassword())
                .build();
    }

    // DTO -> gRPC (RefreshAccessToken)
    public TokenRequest toGrpcRequest(RefreshTokenRequestDto dto) {
        return TokenRequest.newBuilder()
                .setToken(dto.refreshToken())
                .build();
    }

    // gRPC -> DTO (JwtResponse)
    public JwtResponseDto toDto(JwtResponse grpc) {
        return new JwtResponseDto(
                grpc.getAccessToken(),
                grpc.getRefreshToken()
        );
    }
}