package org.example.hwbellspring.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO for {@link org.example.hwbellspring.entity.Car}
 */
@Data
public class CarResponseDto {
    private String vin;
    private String brand;
    private String model;
    private int year;
    private BigDecimal price;
    private boolean available;
}