package org.example.hwbellspring.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.example.hwbellspring.repository.PaymentRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentListener {

    private final LeasingContractRepository contractRepository;
    private final PaymentRepository paymentRepository;

    @RabbitListener(queues = "${rabbitmq.queue.payment}")
    @Transactional
    public void receivePayment(PaymentCreateDto dto) {
        log.info("Received payment DTO from queue: contract={}, amount={}", dto.getContractNumber(), dto.getAmount());

        LeasingContract contract = contractRepository.findById(dto.getContractNumber())
                .orElseThrow(() -> {
                    log.warn("Contract {} not found", dto.getContractNumber());
                    return new RuntimeException("Contract not found");
                });

        if (!contract.isStatus()) {
            log.warn("Contract {} already closed, ignoring payment", contract.getContractNumber());
            return;
        }

        // Найти первый неоплаченный платёж с той же суммой
        Optional<Payment> maybe = contract.getPayments().stream()
                .filter(p -> !p.isStatus() && amountsEqual(p.getAmount(), dto.getAmount()))
                .findFirst();

        if (maybe.isEmpty()) {
            log.warn("No unpaid payment matching amount {} for contract {}, ignoring", dto.getAmount(), dto.getContractNumber());
            return;
        }

        Payment payment = maybe.get();
        payment.setStatus(true);
        paymentRepository.save(payment);
        log.info("Payment #{} for contract {} marked paid", payment.getPaymentNumber(), contract.getContractNumber());

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (allPaid) {
            contract.setStatus(false);
            contract.getCar().setStatus(true);
            contractRepository.save(contract);
            log.info("Contract {} fully paid — closed and car {} released", contract.getContractNumber(), contract.getCar().getVin());
        }
    }

    // небольшая защита от проблем с scale/погрешностью
    private boolean amountsEqual(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) return false;
        return a.compareTo(b) == 0;
        // Если нужны допуски, можно сделать:
        // return a.subtract(b).abs().compareTo(new BigDecimal("0.01")) <= 0;
    }
}
