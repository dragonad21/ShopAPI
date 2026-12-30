package org.example.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.api.dto.AddressRequestDto;
import org.example.api.dto.SupplierRequestDto;
import org.example.api.dto.SupplierResponseDto;
import org.example.domain.service.SupplierService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/suppliers")
@Tag(name = "Поставщики", description = "Операции с поставщиками")
@AllArgsConstructor
public class SupplierController {
    private final SupplierService supplierService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить поставщика", description = "Принимает JSON и сохраняет нового поставщика в БД")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Поставщик успешно создан"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные"),
            @ApiResponse(responseCode = "404", description = "Адрес с указанным addressId не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public SupplierResponseDto create (@RequestBody @Valid SupplierRequestDto dto) {
        return supplierService.create(dto);
    }

    @GetMapping
    @Operation(summary = "Получить всех поставщиков", description = "Возвращает полный список поставщиков")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список поставщиков"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public List<SupplierResponseDto> find() {
        return supplierService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить поставщика по ID", description = "Возвращает поставщика по указанному ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Поставщик найден"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public SupplierResponseDto findById(
            @Parameter(description = "ID поставщика", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        return supplierService.findById(id);
    }

    @PatchMapping("/{id}/address")
    @Operation(summary = "Изменить адрес поставщика", description = "Принимает ID поставщика и новый адрес в виде JSON")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Адрес изменен"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные адреса"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public SupplierResponseDto updateAddress(
            @Parameter(description = "ID поставщика", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,
            @RequestBody @Valid AddressRequestDto dto) {
        return supplierService.updateSupplierAddress(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить поставщика по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Поставщик удален"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void delete(
            @Parameter(description = "ID поставщика", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        supplierService.delete(id);
    }
}