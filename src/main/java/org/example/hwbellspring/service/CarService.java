package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.CarCreateDto;
import org.example.hwbellspring.dto.CarResponseDto;
import org.example.hwbellspring.entity.Car;
import org.example.hwbellspring.mapper.CarMapper;
import org.example.hwbellspring.dao.CarDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarDao carDao;
    private final CarMapper carMapper;

    public CarResponseDto createCar(CarCreateDto dto) {
        if (carDao.findByVin(dto.getVin()) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Автомобиль с VIN " + dto.getVin() + " уже существует");
        }
        Car car = carMapper.toEntity(dto);
        car.setStatus(true);
        carDao.addCar(car);
        return carMapper.toResponseDto(car);
    }

    public List<CarResponseDto> getAllCars() {
        return carDao.findAll().stream()
                .map(carMapper::toResponseDto)
                .toList();
    }

    public List<CarResponseDto> getAvailableCars() {
        return carDao.findAvailable().stream()
                .map(carMapper::toResponseDto)
                .toList();
    }

    public List<CarResponseDto> searchCars(String brand, String model, Integer year) {
        return carDao.search(brand, model, year).stream()
                .map(carMapper::toResponseDto)
                .toList();
    }
}
