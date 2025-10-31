package org.example.hwbellspring.mapper;

import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.dto.PaymentResponseDto;
import org.example.hwbellspring.entity.Payment;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "contractNumber", source = "contractNumber")
    @Mapping(target = "paymentNumber", ignore = true)
    @Mapping(target = "amount", source = "amount")
    @Mapping(target = "status", constant = "true")
    Payment toEntity(PaymentCreateDto dto);

    @Mapping(target = "paid", source = "status")
    PaymentResponseDto toResponseDto(Payment payment);

    List<PaymentResponseDto> toResponseDtoList(List<Payment> payments);
}