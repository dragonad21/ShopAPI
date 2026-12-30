package org.example.datasource.repository;

import org.example.datasource.entites.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    Optional<ProductEntity> findByPhotoIdsContaining(UUID imageId);
}