package org.example.hwbellspring.entity;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    private String vin;
    private String brand;
    private String model;
    private int year;
    private BigDecimal price;
    private boolean status = true;
}
