package org.example.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.example.api.dto.*;
import org.example.api.exception.GlobalExceptionHandler;
import org.example.api.grpc.AuthGrpcClient;
import org.example.api.mapper.AuthMapper;
import org.example.api.security.GoogleAuthService;
import org.example.auth.grpc.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({AuthMapper.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthGrpcClient authGrpcClient;

    @MockitoBean
    private GoogleAuthService googleAuthService;

    @Autowired
    private ObjectMapper objectMapper;

    // ==========================================
    // 1. ТЕСТЫ ДЛЯ /register
    // ==========================================

    @Test
    void register_shouldReturn201_whenValidData() throws Exception {
        RegisterRequestDto dto = new RegisterRequestDto(
                "test@mail.ru", "qwerty123", "Иван", "Иванов", "+79991234567"
        );

        JwtResponse mockResponse = JwtResponse.newBuilder()
                .setAccessToken("access-token")
                .setRefreshToken("refresh-token")
                .build();
        when(authGrpcClient.register(any(RegisterRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()); // 201
    }

    @Test
    void register_shouldReturn400_whenInvalidEmail() throws Exception {
        RegisterRequestDto dto = new RegisterRequestDto(
                "", "qwerty123", "Иван", "Иванов", "+79991234567"
        );

        mockMvc.perform(post("/api/v1/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest()); // 400
    }

    @Test
    void register_shouldReturn409_whenEmailExists() throws Exception {
        RegisterRequestDto dto = new RegisterRequestDto(
                "test@mail.ru", "qwerty123", "Иван", "Иванов", "+79991234567"
        );

        StatusRuntimeException grpcException = Status.ALREADY_EXISTS
                .withDescription("Email already exists")
                .asRuntimeException();
        when(authGrpcClient.register(any(RegisterRequest.class))).thenThrow(grpcException);

        mockMvc.perform(post("/api/v1/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict()); // 409
    }

    // ==========================================
    // 2. ТЕСТЫ ДЛЯ /auth
    // ==========================================

    @Test
    void auth_shouldReturn200_whenValidCredentials() throws Exception {
        AuthRequestDto dto = new AuthRequestDto("test@mail.ru", "qwerty123");

        JwtResponse mockResponse = JwtResponse.newBuilder()
                .setAccessToken("access-token")
                .setRefreshToken("refresh-token")
                .build();
        when(authGrpcClient.authenticate(any(AuthRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()); // 200
    }

    @Test
    void auth_shouldReturn401_whenWrongPassword() throws Exception {
        AuthRequestDto dto = new AuthRequestDto("test@mail.ru", "wrong");

        StatusRuntimeException grpcException = Status.UNAUTHENTICATED
                .withDescription("Wrong credentials")
                .asRuntimeException();
        when(authGrpcClient.authenticate(any(AuthRequest.class))).thenThrow(grpcException);

        mockMvc.perform(post("/api/v1/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized()); // 401
    }

    // ==========================================
    // 3. ТЕСТЫ ДЛЯ /reset
    // ==========================================

    @Test
    void reset_shouldReturn200_whenUserExists() throws Exception {
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto("test@mail.ru");

        when(authGrpcClient.resetPassword(any(ResetPasswordRequest.class)))
                .thenReturn(Empty.newBuilder().build());

        mockMvc.perform(post("/api/v1/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()); // 200
    }

    @Test
    void reset_shouldReturn404_whenUserNotFound() throws Exception {
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto("notfound@mail.ru");

        StatusRuntimeException grpcException = Status.NOT_FOUND
                .withDescription("User not found")
                .asRuntimeException();
        when(authGrpcClient.resetPassword(any(ResetPasswordRequest.class)))
                .thenThrow(grpcException);

        mockMvc.perform(post("/api/v1/reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound()); // 404
    }

    // ==========================================
    // 4. ТЕСТЫ ДЛЯ /reset-confirm
    // ==========================================

    @Test
    void confirmReset_shouldReturn200_whenValidCode() throws Exception {
        ConfirmResetPasswordRequestDto dto = new ConfirmResetPasswordRequestDto("123456", "newpass");

        when(authGrpcClient.confirmResetPassword(any(ConfirmResetPasswordRequest.class)))
                .thenReturn(Empty.newBuilder().build());

        mockMvc.perform(post("/api/v1/reset-confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()); // 200
    }

    @Test
    void confirmReset_shouldReturn400_whenInvalidCode() throws Exception {
        ConfirmResetPasswordRequestDto dto = new ConfirmResetPasswordRequestDto("wrong-code", "newpass");

        StatusRuntimeException grpcException = Status.INVALID_ARGUMENT
                .withDescription("Invalid or expired reset token")
                .asRuntimeException();
        when(authGrpcClient.confirmResetPassword(any(ConfirmResetPasswordRequest.class)))
                .thenThrow(grpcException);

        mockMvc.perform(post("/api/v1/reset-confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest()); // 400
    }

    // ==========================================
    // 5. ТЕСТЫ ДЛЯ /refresh
    // ==========================================

    @Test
    void refresh_shouldReturn200_whenValidToken() throws Exception {
        RefreshTokenRequestDto dto = new RefreshTokenRequestDto("valid-refresh-token");

        JwtResponse mockResponse = JwtResponse.newBuilder()
                .setAccessToken("new-access")
                .setRefreshToken("new-refresh")
                .build();
        when(authGrpcClient.refreshAccessToken(any(TokenRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()); // 200
    }

    @Test
    void refresh_shouldReturn401_whenInvalidToken() throws Exception {
        RefreshTokenRequestDto dto = new RefreshTokenRequestDto("invalid-refresh-token");

        StatusRuntimeException grpcException = Status.UNAUTHENTICATED
                .withDescription("Invalid refresh token")
                .asRuntimeException();
        when(authGrpcClient.refreshAccessToken(any(TokenRequest.class))).thenThrow(grpcException);

        mockMvc.perform(post("/api/v1/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized()); // 401
    }

    // ==========================================
    // 6. ТЕСТЫ ДЛЯ /change (смена пароля)
    // ==========================================

    @Test
    void changePassword_shouldReturn200_whenValid() throws Exception {
        // 1. Создаем фейковый Jwt
        Jwt jwt = new Jwt("token", Instant.now(), Instant.now().plusSeconds(3600),
                Map.of("alg", "none"), Map.of("sub", "uuid-123"));

        // 2. Кладем его в контекст
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        // 3. Готовим DTO и мок
        ChangePasswordRequestDto dto = new ChangePasswordRequestDto("oldpass", "newpass");
        when(authGrpcClient.changePassword(any(ChangePasswordRequest.class)))
                .thenReturn(Empty.newBuilder().build());

        // 4. Выполняем запрос
        mockMvc.perform(post("/api/v1/change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()); // 200

        // 5. Очищаем контекст
        SecurityContextHolder.clearContext();
    }

    @Test
    void changePassword_shouldReturn401_whenInvalidToken() throws Exception {
        // 1. Создаем фейковый Jwt
        Jwt jwt = new Jwt("token", Instant.now(), Instant.now().plusSeconds(3600),
                Map.of("alg", "none"), Map.of("sub", "uuid-123"));

        // 2. Кладем его в контекст
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        // 3. Готовим DTO и мок (выбрасывает ошибку)
        ChangePasswordRequestDto dto = new ChangePasswordRequestDto("oldpass", "newpass");
        StatusRuntimeException grpcException = Status.UNAUTHENTICATED
                .withDescription("Invalid access token")
                .asRuntimeException();
        when(authGrpcClient.changePassword(any(ChangePasswordRequest.class)))
                .thenThrow(grpcException);

        // 4. Выполняем запрос
        mockMvc.perform(post("/api/v1/change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized()); // 401

        // 5. Очищаем контекст
        SecurityContextHolder.clearContext();
    }
}