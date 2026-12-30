package org.example.datasource.repository;

import org.example.datasource.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID>{
    Optional<UserEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<UserEntity> findByResetCode(String resetCode);
    Optional<UserEntity> findByGoogleId(String googleId);
}
