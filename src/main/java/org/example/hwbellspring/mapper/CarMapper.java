package org.example.hwbellspring.mapper;

import org.example.hwbellspring.dto.CarCreateDto;
import org.example.hwbellspring.dto.CarResponseDto;
import org.example.hwbellspring.entity.Car;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CarMapper {

    Car toEntity(CarCreateDto dto);

    @Mapping(target = "available", source = "status")
    CarResponseDto toResponseDto(Car car);
}