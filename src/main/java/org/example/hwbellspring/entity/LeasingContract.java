package org.example.hwbellspring.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "leasing_contracts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeasingContract {

    @Id
    @Column(name = "contract_number", nullable = false)
    private int contractNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_vin", nullable = false)
    private Car car;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false)
    private int month; // срок лизинга в месяцах

    @Column(name = "first_payment", nullable = false)
    private BigDecimal firstPayment;

    @Column(name = "monthly_payment")
    private BigDecimal monthlyPayment;

    @Column(nullable = false)
    private int percent;

    @Column(nullable = false)
    private boolean status = true;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Payment> payments = new ArrayList<>();
}
