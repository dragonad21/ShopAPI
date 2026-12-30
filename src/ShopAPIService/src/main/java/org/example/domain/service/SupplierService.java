package org.example.domain.service;

import org.example.api.dto.AddressRequestDto;
import org.example.api.dto.SupplierRequestDto;
import org.example.api.dto.SupplierResponseDto;

import java.util.List;
import java.util.UUID;

public interface SupplierService {
    SupplierResponseDto create (SupplierRequestDto dto);
    List<SupplierResponseDto> findAll ();
    SupplierResponseDto findById (UUID id);
    SupplierResponseDto updateSupplierAddress (UUID id, AddressRequestDto dto);
    void delete (UUID id);
}
