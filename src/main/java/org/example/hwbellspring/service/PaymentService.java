package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.dto.PaymentResponseDto;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.mapper.PaymentMapper;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.example.hwbellspring.repository.PaymentRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LeasingContractRepository contractRepository;
    private final RabbitTemplate rabbitTemplate;
    private final PaymentMapper paymentMapper;

    @Value("${rabbitmq.exchange.payment}")
    private String paymentExchange;

    @Value("${rabbitmq.routing-key.payment}")
    private String paymentRoutingKey;

    public void sendPaymentToQueue(PaymentCreateDto dto) {
        log.info("sendPaymentToQueue: contract={}, amount={}", dto.getContractNumber(), dto.getAmount());
        rabbitTemplate.convertAndSend(paymentExchange, paymentRoutingKey, dto);
    }

    @Transactional
    public void registerPayment(PaymentCreateDto dto) {
        log.info("registerPayment sync: contract={}, amount={}", dto.getContractNumber(), dto.getAmount());
        LeasingContract contract = contractRepository.findById(dto.getContractNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден"));

        if (!contract.isStatus()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Договор уже закрыт");
        }

        Optional<Payment> maybe = contract.getPayments().stream()
                .filter(p -> !p.isStatus() && amountsEqual(p.getAmount(), dto.getAmount()))
                .findFirst();

        Payment payment = maybe.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Платёж не найден или сумма неверна"));

        payment.setStatus(true);
        paymentRepository.save(payment);
        log.info("Payment #{} for contract {} marked paid (sync)", payment.getPaymentNumber(), contract.getContractNumber());

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (allPaid) {
            contract.setStatus(false);
            if (contract.getCar() != null) {
                contract.getCar().setStatus(true);
            }
            contractRepository.save(contract);
            log.info("Contract {} fully paid — closed", contract.getContractNumber());
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getPaymentsByContract(int contractNumber) {
        List<Payment> payments = paymentRepository.findByContractNumber(contractNumber);
        return paymentMapper.toResponseDtoList(payments);
    }

    private boolean amountsEqual(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) return false;
        return a.compareTo(b) == 0;
        // Если нужна гибкость по cents:
        // return a.subtract(b).abs().compareTo(new BigDecimal("0.01")) <= 0;
    }
}
