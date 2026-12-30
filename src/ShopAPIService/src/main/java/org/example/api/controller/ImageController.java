package org.example.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.example.api.dto.ImageResponseDto;
import org.example.domain.service.ImageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/images")
@Tag(name = "Изображения", description = "Загрузка и получение изображений товаров")
@AllArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Загрузить изображение", description = "Принимает файл и ID товара")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Изображение загружено"),
            @ApiResponse(responseCode = "404", description = "Товар не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ImageResponseDto uploadImage(
            @Parameter(description = "ID товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
            @RequestParam UUID productId,
            @Parameter(description = "Файл изображения")
            @RequestParam("file") MultipartFile file) throws IOException {
        return imageService.uploadImage(file.getBytes(), file.getContentType(), productId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить изображение по ID", description = "Возвращает файл с заголовком application/octet-stream")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Файл изображения"),
            @ApiResponse(responseCode = "404", description = "Изображение не найдено"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ResponseEntity<byte[]> getImageById(
            @Parameter(description = "ID изображения", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        byte[] image = imageService.getImageById(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"image_" + id + ".bin\"")
                .body(image);
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Получить список изображений товара", description = "Возвращает метаданные и байты всех изображений товара")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список изображений"),
            @ApiResponse(responseCode = "404", description = "Товар или изображения не найдены"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public List<ImageResponseDto> getImagesByProductId(
            @Parameter(description = "ID товара", example = "db3c6d40-1beb-4f72-bd82-abc3a49c98fe")
            @PathVariable UUID productId) {
        return imageService.getImagesByProductId(productId);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Заменить изображение", description = "Принимает новый файл и заменяет старое изображение")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Изображение заменено"),
            @ApiResponse(responseCode = "404", description = "Изображение не найдено"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void updateImage(
            @Parameter(description = "ID изображения", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,
            @Parameter(description = "Новый файл изображения")
            @RequestParam("file") MultipartFile file) throws IOException {
        imageService.updateImage(id, file.getBytes(), file.getContentType());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить изображение")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Изображение удалено"),
            @ApiResponse(responseCode = "404", description = "Изображение не найдено"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void deleteImage(
            @Parameter(description = "ID изображения", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        imageService.delete(id);
    }
}