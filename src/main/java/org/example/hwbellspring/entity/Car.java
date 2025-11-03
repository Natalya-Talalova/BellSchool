package org.example.hwbellspring.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @Column(length = 17, nullable = false)
    private String vin;

    private String brand;

    private String model;

    private int year;

    private BigDecimal price;

    private boolean status = true;


}