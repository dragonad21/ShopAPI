package org.example.domain.service;

import lombok.AllArgsConstructor;
import org.example.api.dto.AddressRequestDto;
import org.example.api.dto.SupplierRequestDto;
import org.example.api.dto.SupplierResponseDto;
import org.example.api.exception.AddressNotFoundException;
import org.example.api.exception.SupplierNotFoundException;
import org.example.api.mapper.SupplierMapper;
import org.example.datasource.entites.AddressEntity;
import org.example.datasource.entites.SupplierEntity;
import org.example.datasource.repository.AddressRepository;
import org.example.datasource.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final AddressRepository addressRepository;
    private final SupplierMapper supplierMapper;

    @Override
    @Transactional
    public SupplierResponseDto create(SupplierRequestDto dto) {
        SupplierEntity supplierEntity = supplierMapper.toEntity(dto);

        if (dto.addressId() != null) {
            AddressEntity addressEntity = addressRepository.findById(dto.addressId())
                    .orElseThrow(() -> new AddressNotFoundException(dto.addressId()));
            supplierEntity.setAddress(addressEntity);
        }

        SupplierEntity savedSupplier = supplierRepository.save(supplierEntity);
        return supplierMapper.toResponse(savedSupplier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponseDto> findAll() {
        return supplierRepository.findAll().stream()
                .map(supplierMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponseDto findById(UUID id) {
        return supplierMapper.toResponse(supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id)));
    }

    @Override
    @Transactional
    public SupplierResponseDto updateSupplierAddress(UUID id, AddressRequestDto dto) {
        SupplierEntity supplierEntity = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));

        AddressEntity addressEntity = supplierEntity.getAddress();
        if (addressEntity == null) {
            addressEntity = new AddressEntity();
        }

        addressEntity.setCountry(dto.country());
        addressEntity.setCity(dto.city());
        addressEntity.setStreet(dto.street());

        AddressEntity savedAddress = addressRepository.save(addressEntity);
        supplierEntity.setAddress(savedAddress);

        SupplierEntity updatedSupplier = supplierRepository.save(supplierEntity);
        return supplierMapper.toResponse(updatedSupplier);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!supplierRepository.existsById(id)) {
            throw new SupplierNotFoundException(id);
        }
        supplierRepository.deleteById(id);
    }
}