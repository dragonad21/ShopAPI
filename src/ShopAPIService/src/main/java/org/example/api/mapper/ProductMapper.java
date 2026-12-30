package org.example.api.mapper;

import org.example.api.dto.ProductRequestDto;
import org.example.api.dto.ProductResponseDto;
import org.example.datasource.entites.ProductEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class ProductMapper {

    // Entity -> ResponseDto
    public ProductResponseDto toResponse(ProductEntity entity) {
        if (entity == null) return null;

        UUID supplierId = null;
        if (entity.getSupplier() != null) {
            supplierId = entity.getSupplier().getId();
        }

        List<UUID> imageIds;
        if (entity.getPhotoIds() != null) {
            imageIds = entity.getPhotoIds();
        } else {
            imageIds = List.of();
        }

        return new ProductResponseDto(
                entity.getId(),
                entity.getName(),
                entity.getCategory(),
                entity.getPrice(),
                entity.getAvailableStock(),
                entity.getLastUpdateDate(),
                supplierId,
                imageIds
        );
    }

    // RequestDto -> Entity
    public ProductEntity toEntity(ProductRequestDto dto) {
        if (dto == null) return null;

        ProductEntity entity = new ProductEntity();
        entity.setName(dto.name());
        entity.setCategory(dto.category());
        entity.setPrice(dto.price());
        entity.setAvailableStock(dto.availableStock());
        entity.setLastUpdateDate(LocalDateTime.now());

        return entity;
    }
}