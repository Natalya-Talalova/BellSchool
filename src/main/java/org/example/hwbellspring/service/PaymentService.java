package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.dao.LeasingContractDao;
import org.example.hwbellspring.dao.PaymentDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentDao paymentDao;
    private final LeasingContractDao leasingContractDao;

    public void registerPayment(PaymentCreateDto dto) {
        LeasingContract contract = leasingContractDao.findById(dto.getContractNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден"));

        List<Payment> payments = paymentDao.findByContractNumber(dto.getContractNumber());
        Payment payment = payments.stream()
                .filter(p -> !p.isStatus() && p.getAmount().compareTo(dto.getAmount()) == 0)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Платёж не найден или сумма неверна"));

        paymentDao.markAsPaid(payment.getContractNumber(), payment.getPaymentNumber());

        boolean allPaid = payments.stream().allMatch(Payment::isStatus);
        if (allPaid) {
            leasingContractDao.updateStatus(contract.getContractNumber(), false);
            leasingContractDao.findById(contract.getContractNumber())
                    .ifPresent(c -> leasingContractDao.updateCarStatus(c.getCar().getVin(), true));
        }
        log.info("Платёж зарегистрирован: договор={}, номер платежа={}", dto.getContractNumber(), payment.getPaymentNumber());
    }

    public List<Payment> getPaymentsByContract(int contractNumber) {
        return paymentDao.findByContractNumber(contractNumber);
    }
}
