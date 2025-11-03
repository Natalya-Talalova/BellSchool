package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.LeasingContractCreateDto;
import org.example.hwbellspring.dto.LeasingContractResponseDto;
import org.example.hwbellspring.entity.*;
import org.example.hwbellspring.mapper.LeasingContractMapper;
import org.example.hwbellspring.repository.CarRepository;
import org.example.hwbellspring.repository.ClientRepository;
import org.example.hwbellspring.repository.LeasingContractRepository;
import org.example.hwbellspring.repository.PaymentRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingContractService {

    private final LeasingContractRepository contractRepository;
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final PaymentRepository paymentRepository;

    private final RabbitTemplate rabbitTemplate;

    @Qualifier("leasingContractMapperImpl")
    private final LeasingContractMapper contractMapper;

    @Value("${rabbitmq.exchange.contract}")
    private String contractExchange;

    @Value("${rabbitmq.routing-key.contract}")
    private String contractRoutingKey;

    public void sendContractToQueue(LeasingContractCreateDto dto) {
        log.info("Preparing contract for queue: vin={}, clientSearch={}", dto.getVin(), dto.getClientSearch());

        Client client = clientRepository.search(dto.getClientSearch(), dto.getClientSearch(), dto.getClientSearch())
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден"));

        Car car = carRepository.findById(dto.getVin())
                .filter(Car::isStatus)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Автомобиль недоступен"));

        BigDecimal credit = car.getPrice().subtract(dto.getFirstPayment());
        if (credit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Взнос ≥ стоимости авто");
        }

        BigDecimal monthlyPayment = calculateMonthlyPayment(credit, dto.getPercent(), dto.getMonths());
        int contractNumber = (int) (contractRepository.count() + 1);

        LeasingContract contract = contractMapper.toEntity(dto);
        contract.setContractNumber(contractNumber);
        contract.setCar(car);
        contract.setClient(client);
        contract.setMonthlyPayment(monthlyPayment);
        contract.setMonth(dto.getMonths());
        contract.setFirstPayment(dto.getFirstPayment());
        contract.setPercent(dto.getPercent());
        contract.setStatus(true);

        List<Payment> payments = new ArrayList<>();
        for (int i = 1; i <= dto.getMonths(); i++) {
            Payment p = new Payment();
            p.setContractNumber(contractNumber);
            p.setPaymentNumber(i);
            p.setAmount(monthlyPayment);
            p.setStatus(false);
            p.setContract(contract);
            payments.add(p);
        }
        contract.setPayments(payments);

        rabbitTemplate.convertAndSend(contractExchange, contractRoutingKey, contract);
        log.info("Contract {} sent to queue with {} payments", contractNumber, payments.size());
    }

    // для синхронки
    @Transactional
    public LeasingContractResponseDto createContractSync(LeasingContractCreateDto dto) {
        sendContractToQueue(dto);
        return contractMapper.toResponseDto(contractMapper.toEntity(dto));
    }

    @Transactional
    public void closeContract(int contractNumber) {
        LeasingContract contract = contractRepository.findById(contractNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден"));

        if (!contract.isStatus()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Договор уже закрыт");
        }

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (!allPaid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Есть неоплаченные платежи");
        }

        contract.setStatus(false);
        contract.getCar().setStatus(true);
        contractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getActiveContracts() {
        return contractRepository.findByStatusTrue().stream()
                .map(contractMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getContractsByClient(Long clientId) {
        return contractRepository.findByClientId(clientId).stream()
                .map(contractMapper::toResponseDto)
                .toList();
    }

    private BigDecimal calculateMonthlyPayment(BigDecimal credit, int percent, int months) {
        if (percent == 0) {
            return credit.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }
        double rate = percent / 100.0 / 12;
        return credit.multiply(BigDecimal.valueOf(rate / (1 - Math.pow(1 + rate, -months))))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
