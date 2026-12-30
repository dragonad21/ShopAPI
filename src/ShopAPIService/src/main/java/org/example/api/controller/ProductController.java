package org.example.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.api.dto.ProductRequestDto;
import org.example.api.dto.ProductResponseDto;
import org.example.api.dto.StockDecreaseDto;
import org.example.domain.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Товары", description = "Операции с товарами")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить товар", description = "Принимает JSON и сохраняет новый товар в БД")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Товар успешно добавлен"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные (например, отрицательная цена)"),
            @ApiResponse(responseCode = "404", description = "Поставщик или изображение не найдены"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ProductResponseDto create(@RequestBody @Valid ProductRequestDto dto) {
        return productService.create(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить товар по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Товар найден"),
            @ApiResponse(responseCode = "404", description = "Товар не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ProductResponseDto findById(
            @Parameter(description = "ID товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
            @PathVariable UUID id) {
        return productService.findById(id);
    }

    @GetMapping
    @Operation(summary = "Получить все доступные товары", description = "Возвращает список товаров (можно с пагинацией)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список товаров"),
            @ApiResponse(responseCode = "400", description = "Неверный формат limit или offset"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public List<ProductResponseDto> findAll(
            @Parameter(description = "Количество записей на странице", example = "10")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Смещение (сколько записей пропустить)", example = "0")
            @RequestParam(required = false) Integer offset) {
        return productService.findAll(limit, offset);
    }

    @PatchMapping("/{id}/decrease")
    @Operation(summary = "Уменьшить количество товара", description = "Принимает ID товара и количество для вычитания из остатка")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Количество успешно уменьшено"),
            @ApiResponse(responseCode = "400", description = "Невалидное количество (например, отрицательное или больше остатка)"),
            @ApiResponse(responseCode = "404", description = "Товар не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ProductResponseDto decreaseStock(
            @Parameter(description = "ID товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
            @PathVariable UUID id,
            @RequestBody @Valid StockDecreaseDto dto) {
        return productService.decreaseStock(id, dto.amount());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить товар по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Товар удален"),
            @ApiResponse(responseCode = "404", description = "Товар не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void delete(
            @Parameter(description = "ID товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
            @PathVariable UUID id) {
        productService.delete(id);
    }
}