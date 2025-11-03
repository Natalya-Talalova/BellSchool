package org.example.hwbellspring.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * DTO for {@link org.example.hwbellspring.entity.Payment}
 */
@Data
public class PaymentResponseDto {
    private int contractNumber;
    private int paymentNumber;
    private BigDecimal amount;
    private boolean paid;
}