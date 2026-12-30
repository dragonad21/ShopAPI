package org.example.domain.exceptions;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@GrpcAdvice
public class GlobalGrpcExceptionHandler {

    @GrpcExceptionHandler(EmailAlreadyExistsException.class)
    public StatusRuntimeException handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return Status.ALREADY_EXISTS
                .withDescription("Email already exists")
                .asRuntimeException();

    }

    @GrpcExceptionHandler(WeakPasswordException.class)
    public StatusRuntimeException handleWeakPassword(WeakPasswordException ex) {
        return Status.INVALID_ARGUMENT
                .withDescription("Password must be at least 6 characters")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(UserNotFoundByEmailException.class)
    public StatusRuntimeException handleUserNotFoundByEmail(UserNotFoundByEmailException ex) {
        return Status.NOT_FOUND
                .withDescription("User not found")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(WrongPasswordException.class)
    public StatusRuntimeException handleUnauthenticated(WrongPasswordException ex) {
        return Status.UNAUTHENTICATED
                .withDescription("Wrong credentials")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(InvalidRefreshTokenException.class)
    public StatusRuntimeException handleInvalidRefreshToken(InvalidRefreshTokenException ex) {
        return Status.UNAUTHENTICATED
                .withDescription("Invalid or expired refresh token")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(UserNotFoundByIdException.class)
    public StatusRuntimeException handleUserNotFoundById(UserNotFoundByIdException ex) {
        return Status.NOT_FOUND
                .withDescription("User not found")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(InvalidResetCodeException.class)
    public StatusRuntimeException handleInvalidResetCode(InvalidResetCodeException ex) {
        return Status.INVALID_ARGUMENT
                .withDescription("Invalid or expired reset code")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(InvalidAccessTokenException.class)
    public StatusRuntimeException handleInvalidAccessToken(InvalidAccessTokenException ex) {
        return Status.UNAUTHENTICATED
                .withDescription("Invalid or expired access token")
                .asRuntimeException();
    }

    @GrpcExceptionHandler(InvalidEmailException.class)
    public StatusRuntimeException handleInvalidEmail(InvalidEmailException ex) {
        return Status.INVALID_ARGUMENT
                .withDescription("Invalid email format")
                .asRuntimeException();
    }
}