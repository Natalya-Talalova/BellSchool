package org.example.hwbellspring.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for {@link org.example.hwbellspring.entity.LeasingContract}
 */
@Data
public class LeasingContractResponseDto {
    private int contractNumber;
    private CarResponseDto car;
    private ClientResponseDto client;
    private int months;
    private BigDecimal firstPayment;
    private int percent;
    private boolean active;
    private BigDecimal monthlyPayment; // вычисляемое

    private List<PaymentResponseDto> payments;

    public List<PaymentResponseDto> getPayments() {
        return payments;
    }

    public void setPayments(List<PaymentResponseDto> payments) {
        this.payments = payments;
    }
}