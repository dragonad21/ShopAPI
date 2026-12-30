package org.example.domain.service;

import lombok.AllArgsConstructor;
import org.example.api.dto.ProductRequestDto;
import org.example.api.dto.ProductResponseDto;
import org.example.api.exception.ProductNotFoundException;
import org.example.api.exception.SupplierNotFoundException;
import org.example.api.mapper.ProductMapper;
import org.example.datasource.entites.ProductEntity;
import org.example.datasource.entites.SupplierEntity;
import org.example.datasource.repository.ProductRepository;
import org.example.datasource.repository.SupplierRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponseDto create(ProductRequestDto dto) {
        ProductEntity entity = productMapper.toEntity(dto);

        if (dto.supplierId() != null) {
            SupplierEntity supplier = supplierRepository.findById(dto.supplierId())
                    .orElseThrow(() -> new SupplierNotFoundException(dto.supplierId()));
            entity.setSupplier(supplier);
        }

        if (dto.imageIds() != null) {
            entity.getPhotoIds().addAll(dto.imageIds());
        }

        ProductEntity saved = productRepository.save(entity);
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto findById(UUID id) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return productMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> findAll(Integer limit, Integer offset) {
        if (limit == null && offset == null) {
            return productRepository.findAll().stream()
                    .map(productMapper::toResponse)
                    .collect(Collectors.toList());
        }

        int pageSize = (limit != null && limit > 0) ? limit : 10;
        int offsetValue = (offset != null && offset >= 0) ? offset : 0;
        int pageNumber = offsetValue / pageSize;

        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        return productRepository.findAll(pageable).stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponseDto decreaseStock(UUID id, Integer amount) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Количество для уменьшения должно быть больше 0");
        }

        if (entity.getAvailableStock() < amount) {
            throw new IllegalArgumentException("Недостаточно товара на складе. Доступно: " + entity.getAvailableStock());
        }

        entity.setAvailableStock(entity.getAvailableStock() - amount);
        ProductEntity updated = productRepository.save(entity);
        return productMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}