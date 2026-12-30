package org.example.api.mapper;

import org.example.api.dto.SupplierRequestDto;
import org.example.api.dto.SupplierResponseDto;
import org.example.datasource.entites.SupplierEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SupplierMapper {

    // 1. Entity -> ResponseDto
    public SupplierResponseDto toResponse(SupplierEntity entity) {
        if (entity == null) return null;

        // Безопасно достаем ID адреса, чтобы не было LazyInitializationException
        UUID addressId = null;
        if (entity.getAddress() != null) {
            addressId = entity.getAddress().getId();
        }

        return new SupplierResponseDto(
                entity.getId(),
                entity.getName(),
                addressId,
                entity.getPhoneNumber()
        );
    }

    // 2. RequestDto -> Entity
    public SupplierEntity toEntity(SupplierRequestDto dto) {
        if (dto == null) return null;

        SupplierEntity entity = new SupplierEntity();
        entity.setName(dto.name());
        entity.setPhoneNumber(dto.phoneNumber());

        return entity;
    }
}