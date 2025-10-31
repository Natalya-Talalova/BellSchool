package org.example.hwbellspring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.ClientCreateDto;
import org.example.hwbellspring.dto.ClientResponseDto;
import org.example.hwbellspring.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Клиенты", description = "Управление клиентами")
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @Operation(summary = "Добавить клиента")
    public ResponseEntity<ClientResponseDto> createClient(@Valid @RequestBody ClientCreateDto dto) {
        ClientResponseDto response = clientService.createClient(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск клиента", description = "По ФИО, паспорту или телефону")
    public ResponseEntity<List<ClientResponseDto>> searchClients(@RequestParam String q) {
        return ResponseEntity.ok(clientService.searchClients(q, q, q));
    }

    @GetMapping
    @Operation(summary = "Список всех клиентов")
    public ResponseEntity<List<ClientResponseDto>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }


}