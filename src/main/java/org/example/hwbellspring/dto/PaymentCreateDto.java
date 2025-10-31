package org.example.hwbellspring.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

/**
 * DTO for {@link org.example.hwbellspring.entity.Payment}
 */
@Data
public class PaymentCreateDto {
    @Positive
    private int contractNumber;
    @Positive @Digits(integer = 10, fraction = 2) private BigDecimal amount;
}