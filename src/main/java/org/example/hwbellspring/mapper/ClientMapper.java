package org.example.hwbellspring.mapper;

import org.example.hwbellspring.dto.ClientCreateDto;
import org.example.hwbellspring.dto.ClientResponseDto;
import org.example.hwbellspring.entity.Client;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClientMapper {
    Client toEntity(ClientCreateDto dto);

    ClientResponseDto toResponseDto(Client client);

    @AfterMapping
    default void maskSensitiveData(@MappingTarget ClientResponseDto dto, Client client) {
        String passport = client.getPassportNumber();
        if (passport != null && passport.length() == 10) {
            dto.setPassportNumber("*******" + passport.substring(7));
        }
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Client partialUpdate(ClientCreateDto clientCreateDto, @MappingTarget Client client);
}