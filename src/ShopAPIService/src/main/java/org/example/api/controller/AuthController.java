package org.example.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.api.dto.*;
import org.example.api.grpc.AuthGrpcClient;
import org.example.api.mapper.AuthMapper;
import org.example.api.security.GoogleAuthService;
import org.example.auth.grpc.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Авторизация", description = "Регистрация, вход и сброс пароля")
@AllArgsConstructor
public class AuthController {

    private final AuthGrpcClient authGrpcClient;
    private final AuthMapper authMapper;
    private final GoogleAuthService googleAuthService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Регистрация пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Успешная регистрация"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Email уже существует")
    })
    @SecurityRequirements
    public JwtResponseDto register(@RequestBody @Valid RegisterRequestDto dto) {
        RegisterRequest request = authMapper.toGrpcRequest(dto);
        JwtResponse response = authGrpcClient.register(request);
        return authMapper.toDto(response);
    }

    @PostMapping("/auth")
    @Operation(summary = "Вход в систему")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный вход"),
            @ApiResponse(responseCode = "401", description = "Неверный логин или пароль")
    })
    @SecurityRequirements
    public JwtResponseDto authenticate(@RequestBody @Valid AuthRequestDto dto) {
        AuthRequest request = authMapper.toGrpcRequest(dto);
        JwtResponse response = authGrpcClient.authenticate(request);
        return authMapper.toDto(response);
    }

    @PostMapping("/auth/google")
    @Operation(summary = "Вход через Google")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный вход"),
            @ApiResponse(responseCode = "401", description = "Невалидный Google ID Token")
    })
    @SecurityRequirements
    public JwtResponseDto authenticateGoogle(@RequestBody @Valid GoogleAuthRequestDto dto) {
        return googleAuthService.authenticate(dto.idToken());
    }


    @PostMapping("/reset")
    @Operation(summary = "Запрос на сброс пароля")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Код отправлен"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @SecurityRequirements
    public String resetPassword(@RequestBody @Valid ResetPasswordRequestDto dto) {
        ResetPasswordRequest request = authMapper.toGrpcRequest(dto);
        authGrpcClient.resetPassword(request);
        return "Код для сброса пароля отправлен на почту";
    }

    @PostMapping("/reset-confirm")
    @Operation(summary = "Подтверждение сброса пароля")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пароль изменен"),
            @ApiResponse(responseCode = "400", description = "Неверный код")
    })
    @SecurityRequirements
    public String confirmResetPassword(@RequestBody @Valid ConfirmResetPasswordRequestDto dto){
        ConfirmResetPasswordRequest request = authMapper.toGrpcRequest(dto);
        authGrpcClient.confirmResetPassword(request);
        return "Новый пароль установлен";
    }

    @PostMapping("/change")
    @Operation(summary = "Смена пароля")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пароль изменен"),
            @ApiResponse(responseCode = "400", description = "Неверный токен/пароль"),
            @ApiResponse(responseCode = "401", description = "Нет или невалидный access-токен")
    })
    public String changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid ChangePasswordRequestDto dto
    ) {
        String userId = jwt.getSubject();
        ChangePasswordRequest request = authMapper.toGrpcRequest(userId, dto);
        authGrpcClient.changePassword(request);
        return "Пароль изменен";
    }

    @PostMapping("/refresh")
    @Operation(summary = "Обновить access-токен", description = "Принимает refresh-токен и возвращает новую пару токенов")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Токен обновлён",
                    content = @Content(schema = @Schema(implementation = JwtResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Неверный или истёкший refresh-токен")
    })
    @SecurityRequirements
    public JwtResponseDto refresh(@RequestBody @Valid RefreshTokenRequestDto dto) {
        TokenRequest request = authMapper.toGrpcRequest(dto);
        JwtResponse response = authGrpcClient.refreshAccessToken(request);
        return authMapper.toDto(response);
    }
}
