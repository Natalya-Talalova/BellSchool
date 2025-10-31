package org.example.hwbellspring.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * DTO for {@link org.example.hwbellspring.entity.Car}
 */
@Data
@Getter
@Setter
public class CarCreateDto {

    @NotBlank
    @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$")
    private String vin;

    @NotBlank private String brand;
    @NotBlank private String model;

    @Min(2000) @Max(2025)
    private int year;

    @Positive
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
}