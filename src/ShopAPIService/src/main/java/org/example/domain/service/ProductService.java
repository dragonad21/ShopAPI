package org.example.domain.service;

import org.example.api.dto.ProductRequestDto;
import org.example.api.dto.ProductResponseDto;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductResponseDto create(ProductRequestDto dto);
    ProductResponseDto findById(UUID id);
    List<ProductResponseDto> findAll(Integer limit, Integer offset);
    ProductResponseDto decreaseStock(UUID id, Integer amount);
    void delete(UUID id);
}