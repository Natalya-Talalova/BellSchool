package org.example.hwbellspring.repository;

import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.entity.PaymentId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, PaymentId> {

    List<Payment> findByContractNumber(int contractNumber);

    Optional<Payment> findByContractNumberAndPaymentNumber(
            int contractNumber, int paymentNumber
    );

    List<Payment> findByContractNumberAndStatusFalse(int contractNumber);
}