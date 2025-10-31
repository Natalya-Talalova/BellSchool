package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.LeasingContractCreateDto;
import org.example.hwbellspring.dto.LeasingContractResponseDto;
import org.example.hwbellspring.entity.*;
import org.example.hwbellspring.mapper.LeasingContractMapper;
import org.example.hwbellspring.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
    @Autowired
    @Qualifier("leasingContractMapperImpl")
    private final LeasingContractMapper contractMapper;
    private final ContractFileService contractFileService;

    @Transactional
    public LeasingContractResponseDto createContract(LeasingContractCreateDto dto) {
        log.info("Создание договора для клиента '{}' и автомобиля '{}'", dto.getClientSearch(), dto.getVin());

        Client client = clientRepository.search(dto.getClientSearch(), dto.getClientSearch(), dto.getClientSearch())
                .stream().findFirst()
                .orElseThrow(() -> {
                    log.warn("Клиент '{}' не найден", dto.getClientSearch());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден");
                });

        Car car = carRepository.findById(dto.getVin())
                .filter(Car::isStatus)
                .orElseThrow(() -> {
                    log.warn("Автомобиль '{}' недоступен", dto.getVin());
                    return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Автомобиль недоступен");
                });

        BigDecimal credit = car.getPrice().subtract(dto.getFirstPayment());
        if (credit.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Первоначальный взнос {} больше или равен стоимости автомобиля {}", dto.getFirstPayment(), car.getPrice());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Взнос ≥ стоимости авто");
        }

        BigDecimal monthlyPayment = calculateMonthlyPayment(credit, dto.getPercent(), dto.getMonths());
        int contractNumber = contractRepository.findAll().size() + 1;

        log.info("Генерируем номер договора: {}", contractNumber);

        LeasingContract contract = contractMapper.toEntity(dto);
        contract.setContractNumber(contractNumber);
        contract.setCar(car);
        contract.setClient(client);
        contract.setMonthlyPayment(monthlyPayment);

        List<Payment> payments = new ArrayList<>();
        for (int i = 1; i <= dto.getMonths(); i++) {
            Payment p = Payment.builder()
                    .contractNumber(contractNumber)
                    .paymentNumber(i)
                    .amount(monthlyPayment)
                    .status(false)
                    .contract(contract)
                    .build();
            payments.add(p);
        }
        contract.setPayments(payments);

        car.setStatus(false);
        carRepository.save(car);

        contract = contractRepository.save(contract);
        log.info("Договор {} успешно создан и сохранён в БД и файле с {} платежами", contractNumber, payments.size());

        return contractMapper.toResponseDto(contract);
    }

    @Transactional
    public void closeContract(int contractNumber) {
        log.info("Попытка закрыть договор {}", contractNumber);

        LeasingContract contract = contractRepository.findById(contractNumber)
                .orElseThrow(() -> {
                    log.warn("Договор {} не найден", contractNumber);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден");
                });

        if (!contract.isStatus()) {
            log.warn("Договор {} уже закрыт", contractNumber);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Договор уже закрыт");
        }

        boolean allPaid = contract.getPayments().stream().allMatch(Payment::isStatus);
        if (!allPaid) {
            log.warn("Договор {} содержит неоплаченные платежи", contractNumber);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Есть неоплаченные платежи");
        }

        contract.setStatus(false);
        contract.getCar().setStatus(true);
        contractRepository.save(contract);

        log.info("Договор {} успешно закрыт", contractNumber);
    }


    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getActiveContracts() {
        log.info("Получение списка активных договоров");
        return contractRepository.findByStatusTrue().stream()
                .map(contractMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeasingContractResponseDto> getContractsByClient(Long clientId) {
        log.info("Получение договоров для клиента id={}", clientId);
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