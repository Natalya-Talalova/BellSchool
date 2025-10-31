package org.example.hwbellspring.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hwbellspring.dto.CarCreateDto;
import org.example.hwbellspring.dto.CarResponseDto;
import org.example.hwbellspring.service.CarService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Tag(name = "Автомобили", description = "Управление автопарком")
public class CarController {

    private final CarService carService;

    @PostMapping
    @Operation(summary = "Добавить автомобиль", description = "VIN должен быть уникальным")
    public ResponseEntity<CarResponseDto> createCar(@Valid @RequestBody CarCreateDto dto) {
        CarResponseDto response = carService.createCar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Все автомобили")
    public ResponseEntity<List<CarResponseDto>> getAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @GetMapping("/available")
    @Operation(summary = "Доступные автомобили")
    public ResponseEntity<List<CarResponseDto>> getAvailableCars() {
        return ResponseEntity.ok(carService.getAvailableCars());
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск авто", description = "По марке, модели или году")
    public ResponseEntity<List<CarResponseDto>> searchCars(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(carService.searchCars(brand, model, year));
    }
}