package org.example.domain.service;

import lombok.AllArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.example.auth.grpc.*;
import org.example.datasource.entity.UserEntity;
import org.example.datasource.repository.UserRepository;
import org.example.domain.exceptions.*;

import org.example.security.JwtProvider;
import org.hibernate.validator.internal.constraintvalidators.bv.EmailValidator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService{

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public JwtResponse register(RegisterRequest request) {

        if (!new EmailValidator().isValid(request.getEmail(), null)) {
            throw new InvalidEmailException(request.getEmail());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        if (request.getPassword().length() < 6) {
            throw new WeakPasswordException();
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());
        UserEntity user = new UserEntity();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordHash);
        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setPhoneNumber(request.getPhone());
        user.setRegistrationDate(LocalDateTime.now());

        userRepository.save(user);

        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user);

        return JwtResponse.newBuilder()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken)
                .build();
    }

    @Override
    public JwtResponse authenticate(AuthRequest request) {

        Optional<UserEntity> userOpt = userRepository.findByEmail(request.getEmail());

        if (userOpt.isEmpty()) {
            throw new UserNotFoundByEmailException(request.getEmail());
        }

        UserEntity user = userOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
           throw new WrongPasswordException();
        }

        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user);
        return JwtResponse.newBuilder()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken)
                .build();
    }

    @Override
    public JwtResponse authenticateWithGoogle(GoogleAuthRequest request) {
        String googleId = request.getGoogleId();
        String email = request.getEmail();

        Optional<UserEntity> byGoogleId = userRepository.findByGoogleId(googleId);

        UserEntity user;

        if (byGoogleId.isPresent()) {
            user = byGoogleId.get();
            if (updateUserFromGoogle(user, request)) {
                userRepository.save(user);
            }
        } else {
            Optional<UserEntity> byEmail = userRepository.findByEmail(email);
            if (byEmail.isPresent()) {
                user = byEmail.get();
                user.setGoogleId(googleId);
                updateUserFromGoogle(user, request);
                userRepository.save(user);
            } else {
                user = createGoogleUser(request);
            }
        }

        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user);
        return JwtResponse.newBuilder()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken)
                .build();
    }

    private boolean updateUserFromGoogle(UserEntity user, GoogleAuthRequest request) {
        boolean changed = false;

        if (!request.getEmail().isEmpty() && !request.getEmail().equals(user.getEmail())) {
            user.setEmail(request.getEmail());
            changed = true;
        }
        if (!request.getName().isEmpty() && !request.getName().equals(user.getName())) {
            user.setName(request.getName());
            changed = true;
        }
        if (!request.getSurname().isEmpty() && !request.getSurname().equals(user.getSurname())) {
            user.setSurname(request.getSurname());
            changed = true;
        }
        if (!request.getPicture().isEmpty() && !request.getPicture().equals(user.getAvatarUrl())) {
            user.setAvatarUrl(request.getPicture());
            changed = true;
        }

        return changed;
    }

    private UserEntity createGoogleUser(GoogleAuthRequest request) {
        UserEntity user = new UserEntity();
        user.setGoogleId(request.getGoogleId());
        user.setEmail(request.getEmail());
        user.setName(request.getName().isEmpty() ? "Google" : request.getName());
        user.setSurname(request.getSurname().isEmpty() ? "User" : request.getSurname());
        user.setAvatarUrl(request.getPicture().isEmpty() ? null : request.getPicture());
        user.setPasswordHash(null);
        user.setPhoneNumber(null);
        user.setRegistrationDate(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Override
    public JwtResponse refreshAccessToken(TokenRequest request) {
        String refreshToken = request.getToken();
        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new InvalidRefreshTokenException();
        }

        String userIdStr = jwtProvider.getRefreshClaims(refreshToken).getSubject();
        UUID userId = UUID.fromString(userIdStr);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundByIdException(userId));

        String newAccessToken = jwtProvider.generateAccessToken(user);

        return JwtResponse.newBuilder()
                .setAccessToken(newAccessToken)
                .setRefreshToken(refreshToken)
                .build();
    }

    @Override
    public Empty changePassword(ChangePasswordRequest request) {
        UUID userId = UUID.fromString(request.getUserId());
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundByIdException(userId));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new WrongPasswordException();
        }

        if (request.getNewPassword().length() < 6) {
            throw new WeakPasswordException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return Empty.newBuilder().build();
    }

    @Override
    public Empty resetPassword(ResetPasswordRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundByEmailException(request.getEmail()));

        String resetCode = String.format("%06d", new Random().nextInt(999999));
        String resetCodeHash = DigestUtils.sha256Hex(resetCode); // Хэшируем для бд

        user.setResetCode(resetCodeHash);
        user.setResetCodeExpiresAt(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        // Затычка отправки на почту
        System.out.println("========================================");
        System.out.println("СБРОС ПАРОЛЯ ДЛЯ: " + user.getEmail());
        System.out.println("Ваш код для сброса: " + resetCode);
        System.out.println("Код действует 15 минут.");
        System.out.println("========================================");

        return Empty.newBuilder().build();
    }

    @Override
    public Empty confirmResetPassword(ConfirmResetPasswordRequest request) {
        String incomingTokenHash = DigestUtils.sha256Hex(request.getResetCode());

        UserEntity user = userRepository.findByResetCode(incomingTokenHash)
                .orElseThrow(InvalidResetCodeException::new);

        if (user.getResetCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidResetCodeException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));

        // Очищаем токен
        user.setResetCode(null);
        user.setResetCodeExpiresAt(null);
        userRepository.save(user);

        return Empty.newBuilder().build();
    }
}
