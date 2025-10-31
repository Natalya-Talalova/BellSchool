package org.example.hwbellspring.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * DTO for {@link org.example.hwbellspring.entity.LeasingContract}
 */
@Data
@Getter
@Setter
public class LeasingContractCreateDto {
    @NotBlank
    private String clientSearch;
    @NotBlank @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$") private String vin;
    @Min(1) @Max(120) private int months;
    @Positive
    private BigDecimal firstPayment;
    @Min(0) @Max(100) private int percent;
}