package org.example.domain.service;

import org.example.api.dto.*;

import java.util.List;
import java.util.UUID;

public interface ClientService {
    ClientResponseDto create(ClientRequestDto dto);
    List<ClientResponseDto> findByNameSurname (String name, String surname);
    List<ClientResponseDto> findAll(Integer limit, Integer offset);
    ClientResponseDto updateClientAddress(UUID id, AddressRequestDto dto);
    ClientResponseDto patch(UUID id, ClientPatchDto dto);
    void delete(UUID id);
}