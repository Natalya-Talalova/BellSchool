package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.LeasingContractCreateDto;
import org.example.hwbellspring.dto.LeasingContractResponseDto;
import org.example.hwbellspring.entity.Car;
import org.example.hwbellspring.entity.Client;
import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Payment;
import org.example.hwbellspring.mapper.LeasingContractMapper;
import org.example.hwbellspring.dao.CarDao;
import org.example.hwbellspring.dao.ClientDao;
import org.example.hwbellspring.dao.LeasingContractDao;
import org.example.hwbellspring.dao.PaymentDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeasingContractService {

    private final LeasingContractDao leasingContractDao;
    private final CarDao carDao;
    private final ClientDao clientDao;
    private final PaymentDao paymentDao;
    @Autowired
    @Qualifier("leasingContractMapperImpl")
    private final LeasingContractMapper contractMapper;

    public LeasingContractResponseDto createContract(LeasingContractCreateDto dto) {
        log.info("Создание договора: клиент={}, авто={}", dto.getClientSearch(), dto.getVin());

        Client client = clientDao.search(dto.getClientSearch(), dto.getClientSearch(), dto.getClientSearch())
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден"));

        Car car = carDao.findByVin(dto.getVin());
        if (!car.isStatus()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Автомобиль недоступен");
        }

        BigDecimal credit = car.getPrice().subtract(dto.getFirstPayment());
        if (credit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Взнос ≥ стоимости авто");
        }

        BigDecimal monthlyPayment = calculateMonthlyPayment(credit, dto.getPercent(), dto.getMonths());
        int contractNumber = leasingContractDao.getNextContractNumber();

        LeasingContract contract = contractMapper.toEntity(dto);
        contract.setContractNumber(contractNumber);
        contract.setCar(car);
        contract.setClient(client);
        contract.setMonthlyPayment(monthlyPayment);

        leasingContractDao.addContract(contract);

        List<Payment> payments = new ArrayList<>();
        for (int i = 1; i <= dto.getMonths(); i++) {
            Payment payment = new Payment(contractNumber, i, monthlyPayment, false);
            paymentDao.addPayment(payment);
            payments.add(payment);
        }

        carDao.updateStatus(car.getVin(), false);

        log.info("Договор {} создан с {} платежами", contractNumber, payments.size());
        return contractMapper.toResponseDto(contract);
    }

    public void closeContract(int contractNumber) {
        LeasingContract contract = leasingContractDao.findById(contractNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Договор не найден"));

        List<Payment> payments = paymentDao.findByContractNumber(contractNumber);
        boolean allPaid = payments.stream().allMatch(Payment::isStatus);
        if (!allPaid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Есть неоплаченные платежи");
        }

        contract.setStatus(false);
        leasingContractDao.updateStatus(contractNumber, false);
        carDao.updateStatus(contract.getCar().getVin(), true);

        log.info("Договор {} закрыт", contractNumber);
    }

    public List<LeasingContractResponseDto> getActiveContracts() {
        return leasingContractDao.findByStatus(true).stream()
                .map(contractMapper::toResponseDto)
                .toList();
    }

    public List<LeasingContractResponseDto> getContractsByClient(Long clientId) {
        return leasingContractDao.findByClientId(clientId).stream()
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
