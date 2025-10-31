package org.example.hwbellspring.mapper;

import org.example.hwbellspring.dto.LeasingContractCreateDto;
import org.example.hwbellspring.dto.LeasingContractResponseDto;
import org.example.hwbellspring.entity.LeasingContract;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {CarMapper.class, ClientMapper.class, PaymentMapper.class})
public abstract class LeasingContractMapper {

    @Autowired
    protected CarMapper carMapper;

    @Autowired
    protected ClientMapper clientMapper;

    @Autowired
    protected PaymentMapper paymentMapper;

    @Mapping(target = "contractNumber", ignore = true)
    @Mapping(target = "car", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "status", constant = "true")
    @Mapping(target = "payments", ignore = true)
    public abstract LeasingContract toEntity(LeasingContractCreateDto dto);

    @Mapping(target = "active", source = "status")
    @Mapping(target = "monthlyPayment", expression = "java(calculateMonthlyPayment(contract))")
    public abstract LeasingContractResponseDto toResponseDto(LeasingContract contract);

    public abstract List<LeasingContractResponseDto> toResponseDtoList(List<LeasingContract> contracts);

    protected BigDecimal calculateMonthlyPayment(LeasingContract contract) {
        if (contract.getPercent() == 0) return null;

        BigDecimal credit = contract.getCar().getPrice().subtract(contract.getFirstPayment());
        double monthlyRate = contract.getPercent() / 100.0 / 12;

        return credit.multiply(
                BigDecimal.valueOf(monthlyRate / (1 - Math.pow(1 + monthlyRate, -contract.getMonth())))
        ).setScale(2, RoundingMode.HALF_UP);
    }

    @AfterMapping
    protected void afterToResponseDto(LeasingContract contract, @MappingTarget LeasingContractResponseDto dto) {
        dto.setPayments(paymentMapper.toResponseDtoList(contract.getPayments()));
    }
}