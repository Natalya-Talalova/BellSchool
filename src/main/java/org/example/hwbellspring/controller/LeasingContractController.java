package org.example.hwbellspring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.LeasingContractCreateDto;
import org.example.hwbellspring.dto.LeasingContractResponseDto;
import org.example.hwbellspring.service.LeasingContractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leasing-contracts")
@RequiredArgsConstructor
@Tag(name = "Лизинговые договоры", description = "Создание и управление договорами")
public class LeasingContractController {

    private final LeasingContractService contractService;

    @PostMapping
    @Operation(summary = "Создать договор", description = "Клиент ищется по ФИО/паспорту/телефону")
    public ResponseEntity<LeasingContractResponseDto> createContract(
            @Valid @RequestBody LeasingContractCreateDto dto) {
        LeasingContractResponseDto response = contractService.createContract(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Активные договоры")
    public ResponseEntity<List<LeasingContractResponseDto>> getActiveContracts() {
        return ResponseEntity.ok(contractService.getActiveContracts());
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Договоры клиента")
    public ResponseEntity<List<LeasingContractResponseDto>> getContractsByClient(
            @PathVariable Long clientId) {
        return ResponseEntity.ok(contractService.getContractsByClient(clientId));
    }

    @PatchMapping("/{contractNumber}/close")
    @Operation(summary = "Закрыть договор", description = "Только если все платежи оплачены")
    public ResponseEntity<Void> closeContract(@PathVariable int contractNumber) {
        contractService.closeContract(contractNumber);
        return ResponseEntity.noContent().build();
    }
}