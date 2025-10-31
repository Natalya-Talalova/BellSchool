package org.example.hwbellspring.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeasingContract {
    private int contractNumber;
    private Car car;
    private Client client;
    private int month; // срок лизинга
    private BigDecimal firstPayment;
    private BigDecimal monthlyPayment;
    private int percent;
    private boolean status = true;
    private List<Payment> payments = new ArrayList<>();
}

