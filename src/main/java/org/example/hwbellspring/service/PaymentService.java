package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.example.hwbellspring.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LeasingContractRepository contractRepository;

    @Transactional
    public void registerPayment(PaymentCreateDto dto) {
        log.info("Попытка зарегистрировать платеж: договор={}, сумма={}", dto.getContractNumber(), dto.getAmount());

        LeasingContract contract = contractRepository.findById(dto.getContractNumber())
                .orElseThrow(() -> {
                    log.warn("Договор {} не найден", dto.getContractNumber());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден");
                });

        if (!contract.isStatus()) {
            log.warn("Договор {} уже закрыт", dto.getContractNumber());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Договор уже закрыт");
        }

        Payment payment = contract.getPayments().stream()
                .filter(p -> !p.isStatus() && p.getAmount().compareTo(dto.getAmount()) == 0)
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Платёж не найден или сумма неверна: договор={}, сумма={}", dto.getContractNumber(), dto.getAmount());
                    return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Платёж не найден или сумма неверна");
                });

        payment.setStatus(true);
        paymentRepository.save(payment);
        log.info("Платёж успешно зарегистрирован: договор={}, номер платежа={}", dto.getContractNumber(), payment.getPaymentNumber());

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (allPaid) {
            contract.setStatus(false);
            contract.getCar().setStatus(true);
            contractRepository.save(contract);
            log.info("Договор {} полностью оплачен и закрыт", dto.getContractNumber());
        }
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByContract(int contractNumber) {
        log.info("Получение всех платежей для договора {}", contractNumber);
        return paymentRepository.findByContractNumber(contractNumber);
    }
}
