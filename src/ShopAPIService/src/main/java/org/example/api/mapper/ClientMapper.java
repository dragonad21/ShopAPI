package org.example.api.mapper;

import org.example.api.dto.ClientRequestDto;
import org.example.api.dto.ClientResponseDto;
import org.example.datasource.entites.ClientEntity;
import org.example.domain.enums.Gender;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ClientMapper {

    // 1. Entity -> ResponseDto
    public ClientResponseDto toResponse(ClientEntity entity) {
        if (entity == null) return null;

        UUID addressId = null;
        if (entity.getAddress() != null) {
            addressId = entity.getAddress().getId();
        }

        return new ClientResponseDto(
                entity.getId(),
                entity.getName(),
                entity.getSurname(),
                entity.getBirthday(),
                entity.getGender(),
                entity.getRegistrationDate(),
                addressId
        );
    }

    // 2. RequestDto -> Entity
    public ClientEntity toEntity(ClientRequestDto dto) {
        if (dto == null) return null;

        ClientEntity entity = new ClientEntity();
        entity.setName(dto.name());
        entity.setSurname(dto.surname());
        entity.setBirthday(dto.birthday());

        if (dto.gender() != null) {
            entity.setGender(Gender.valueOf(dto.gender()));
        }

        entity.setRegistrationDate(LocalDateTime.now());

        return entity;
    }
}