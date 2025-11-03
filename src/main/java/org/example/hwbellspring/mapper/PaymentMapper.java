package org.example.hwbellspring.mapper;

import org.example.hwbellspring.dto.PaymentCreateDto;
import org.example.hwbellspring.dto.PaymentResponseDto;
import org.example.hwbellspring.entity.Payment;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaymentMapper {

    @Mapping(target = "paymentNumber", ignore = true)
    @Mapping(target = "status", constant = "false")
    @Mapping(target = "contract", ignore = true) // связь ставим в сервисе/слушателе
    Payment toEntity(PaymentCreateDto dto);

    @Mapping(target = "contractNumber", source = "contractNumber")
    @Mapping(target = "paymentNumber", source = "paymentNumber")
    @Mapping(target = "amount", source = "amount")
    @Mapping(target = "paid", source = "status")
    PaymentResponseDto toResponseDto(Payment payment);

    List<PaymentResponseDto> toResponseDtoList(List<Payment> payments);

    @AfterMapping
    default void ensureContractNumber(@MappingTarget PaymentResponseDto dto, Payment payment) {
        if (dto != null && payment != null && dto.getContractNumber() == 0) {
            dto.setContractNumber(payment.getContractNumber());
        }
    }
}
