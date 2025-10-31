package org.example.hwbellspring.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    private int contractNumber;
    private int paymentNumber;
    private BigDecimal amount;
    private boolean status = false;
}

