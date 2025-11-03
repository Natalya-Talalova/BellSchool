package org.example.hwbellspring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hwbellspring.dto.CarCreateDto;
import org.example.hwbellspring.dto.CarResponseDto;
import org.example.hwbellspring.entity.Car;
import org.example.hwbellspring.mapper.CarMapper;
import org.example.hwbellspring.repository.CarRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final CarMapper carMapper;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.car}")
    private String carExchange;

    @Value("${rabbitmq.routing-key.car}")
    private String carRoutingKey;

    public void sendCarToQueue(CarCreateDto dto) {
        log.info("Sending car to queue: vin={}", dto.getVin());
        if (dto == null) throw new IllegalArgumentException("dto is null");
        if (carRepository.existsById(dto.getVin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Автомобиль с VIN " + dto.getVin() + " уже существует");
        }

        Car car = carMapper.toEntity(dto);
        car.setStatus(true);
        rabbitTemplate.convertAndSend(carExchange, carRoutingKey, car);
    }

    // для синхронки
    @Transactional
    public CarResponseDto createCar(CarCreateDto dto) {
        if (carRepository.existsById(dto.getVin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Автомобиль с VIN " + dto.getVin() + " уже существует");
        }
        Car car = carMapper.toEntity(dto);
        car.setStatus(true);
        car = carRepository.save(car);
        return carMapper.toResponseDto(car);
    }

    @Transactional(readOnly = true)
    public List<CarResponseDto> getAllCars() {
        return carRepository.findAll().stream()
                .map(carMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CarResponseDto> getAvailableCars() {
        return carRepository.findByStatusTrue().stream()
                .map(carMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CarResponseDto> searchCars(String brand, String model, Integer year) {
        return carRepository.search(brand, model, year).stream()
                .map(carMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Car findByVin(String vin) {
        return carRepository.findById(vin).orElse(null);
    }
}
