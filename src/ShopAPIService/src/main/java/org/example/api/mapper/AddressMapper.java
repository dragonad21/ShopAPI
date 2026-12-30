package org.example.api.mapper;

import org.example.api.dto.AddressRequestDto;
import org.example.api.dto.AddressResponseDto;
import org.example.datasource.entites.AddressEntity;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    // RequestDto -> Entity
    public AddressEntity toEntity(AddressRequestDto dto) {
        if (dto == null) return null;

        AddressEntity entity = new AddressEntity();
        entity.setCountry(dto.country());
        entity.setCity(dto.city());
        entity.setStreet(dto.street());
        return entity;
    }

    // Entity -> ResponseDto
    public AddressResponseDto toResponse(AddressEntity entity) {
        if (entity == null) return null;

        return new AddressResponseDto(
                entity.getId(),
                entity.getCountry(),
                entity.getCity(),
                entity.getStreet()
        );
    }
}