package org.example.domain.service;

import lombok.AllArgsConstructor;
import org.example.api.dto.*;
import org.example.api.exception.AddressNotFoundException;
import org.example.api.exception.ClientNotFoundException;
import org.example.api.mapper.ClientMapper;
import org.example.datasource.entites.AddressEntity;
import org.example.datasource.entites.ClientEntity;
import org.example.datasource.repository.AddressRepository;
import org.example.datasource.repository.ClientRepository;
import org.example.domain.enums.Gender;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final AddressRepository addressRepository;
    private final ClientMapper clientMapper;

    @Override
    @Transactional
    public ClientResponseDto create(ClientRequestDto dto) {
        ClientEntity clientEntity = clientMapper.toEntity(dto);

        if (dto.addressId() != null) {
            AddressEntity address = addressRepository.findById(dto.addressId())
                    .orElseThrow(() -> new AddressNotFoundException(dto.addressId()));
            clientEntity.setAddress(address);
        }

        ClientEntity savedClient = clientRepository.save(clientEntity);
        return clientMapper.toResponse(savedClient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> findByNameSurname(String name, String surname) {
        return clientRepository.findByNameAndSurname(name, surname).stream()
                .map(clientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> findAll(Integer limit, Integer offset) {
        if (limit == null && offset == null) {
            return clientRepository.findAll().stream()
                    .map(clientMapper::toResponse)
                    .collect(Collectors.toList());
        }

        int pageSize = (limit != null && limit > 0) ? limit : 10;
        int offsetValue = (offset != null && offset >= 0) ? offset : 0;
        int pageNumber = offsetValue / pageSize;

        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        return clientRepository.findAll(pageable).stream()
                .map(clientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ClientResponseDto updateClientAddress(UUID clientId, AddressRequestDto dto) {
        ClientEntity client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));

        AddressEntity address = client.getAddress();
        if (address == null) {
            address = new AddressEntity();
        }

        address.setCountry(dto.country());
        address.setCity(dto.city());
        address.setStreet(dto.street());

        AddressEntity savedAddress = addressRepository.save(address);
        client.setAddress(savedAddress);

        ClientEntity updatedClient = clientRepository.save(client);
        return clientMapper.toResponse(updatedClient);
    }

    @Override
    @Transactional
    public ClientResponseDto patch(UUID id, ClientPatchDto dto) {
        ClientEntity client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));

        if (dto.name() != null) client.setName(dto.name());
        if (dto.surname() != null) client.setSurname(dto.surname());
        if (dto.birthday() != null) client.setBirthday(dto.birthday());
        if (dto.gender() != null) client.setGender(Gender.valueOf(dto.gender()));

        if (dto.addressId() != null) {
            AddressEntity address = addressRepository.findById(dto.addressId())
                    .orElseThrow(() -> new AddressNotFoundException(dto.addressId()));
            client.setAddress(address);
        }

        ClientEntity updated = clientRepository.save(client);
        return clientMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!clientRepository.existsById(id)) {
            throw new ClientNotFoundException(id);
        }
        clientRepository.deleteById(id);
    }
}