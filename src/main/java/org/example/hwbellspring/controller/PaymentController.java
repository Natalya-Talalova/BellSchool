package org.example.hwbellspring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.dto.PaymentResponseDto;
import org.example.hwbellspring.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Платежи", description = "Регистрация платежей")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Зарегистрировать платёж (асинхронно)")
    public ResponseEntity<Void> registerPayment(@Valid @RequestBody PaymentCreateDto dto) {
        paymentService.sendPaymentToQueue(dto);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @GetMapping("/contract/{contractNumber}")
    @Operation(summary = "Платежи по договору")
    public ResponseEntity<List<PaymentResponseDto>> getPaymentsByContract(@PathVariable int contractNumber) {
        List<PaymentResponseDto> payments = paymentService.getPaymentsByContract(contractNumber);
        List<PaymentResponseDto> response = payments.stream().map(p -> {
            PaymentResponseDto dto = new PaymentResponseDto();
            dto.setPaymentNumber(p.getPaymentNumber());
            dto.setAmount(p.getAmount());
            dto.setPaid(p.isPaid());
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
