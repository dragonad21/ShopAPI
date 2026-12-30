package org.example.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.api.dto.*;
import org.example.domain.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clients")
@Tag(name = "Клиенты", description = "Операции с клиентами")
@AllArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать клиента", description = "Принимает JSON и сохраняет нового клиента в БД")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Клиент успешно создан"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные"),
            @ApiResponse(responseCode = "404", description = "Адрес с указанным addressId не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ClientResponseDto create(@RequestBody @Valid ClientRequestDto dto) {
        return clientService.create(dto);
    }

    @GetMapping("/search")
    @Operation(summary = "Найти клиентов по имени и фамилии", description = "Возвращает список клиентов или пустой список, если не найдено")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список найденных клиентов (может быть пустым)"),
            @ApiResponse(responseCode = "400", description = "Пропущены обязательные параметры (name или surname)"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public List<ClientResponseDto> findByNameSurname(
            @Parameter(description = "Имя клиента", example = "Иван")
            @RequestParam String name,
            @Parameter(description = "Фамилия клиента", example = "Иванов")
            @RequestParam String surname) {
        return clientService.findByNameSurname(name, surname);
    }

    @GetMapping
    @Operation(summary = "Получить всех клиентов", description = "С пагинацией или без (если limit и offset не переданы)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список клиентов"),
            @ApiResponse(responseCode = "400", description = "Неверный формат limit или offset (не число)"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public List<ClientResponseDto> findAll(
            @Parameter(description = "Количество записей на странице", example = "10")
            @RequestParam(required = false) Integer limit,
            @Parameter(description = "Смещение (сколько записей пропустить)", example = "0")
            @RequestParam(required = false) Integer offset) {
        return clientService.findAll(limit, offset);
    }

    @PatchMapping("/{id}/address")
    @Operation(summary = "Изменить адрес клиента", description = "Принимает ID клиента и новый адрес в виде JSON")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Адрес изменен"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные адреса (пустой город или улица)"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ClientResponseDto updateAddress(
            @Parameter(description = "ID клиента", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,
            @RequestBody @Valid AddressRequestDto dto) {
        return clientService.updateClientAddress(id, dto);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Частично обновить клиента", description = "Обновляет только переданные поля (имя, фамилия и т.д.)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент обновлен"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные (например, пустое имя)"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ClientResponseDto patch(
            @Parameter(description = "ID клиента", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,
            @RequestBody @Valid ClientPatchDto dto) {
        return clientService.patch(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить клиента", description = "Удаляет клиента по его ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Клиент удален"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void delete(
            @Parameter(description = "ID клиента", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {
        clientService.delete(id);
    }
}