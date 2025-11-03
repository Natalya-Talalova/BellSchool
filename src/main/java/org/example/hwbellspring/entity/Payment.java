package org.example.hwbellspring.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@IdClass(PaymentId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @Column(name = "contract_number")
    private int contractNumber;

    @Id
    @Column(name = "payment_number")
    private int paymentNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private boolean status = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @JoinColumn(name = "contract_number", insertable = false, updatable = false)
    private LeasingContract contract;
}
