package org.example.hwbellspring.repository;

import org.example.hwbellspring.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Arrays;
import java.util.List;

public interface CarRepository extends JpaRepository<Car, String> {

    List<Car> findByBrandContainingIgnoreCase(String brand);
    List<Car> findByModelContainingIgnoreCase(String model);
    List<Car> findByYear(int year);

    // Универсальный метод (опционально)
    @Query("SELECT c FROM Car c WHERE " +
            "(:brand IS NULL OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :brand, '%'))) AND " +
            "(:model IS NULL OR LOWER(c.model) LIKE LOWER(CONCAT('%', :model, '%'))) AND " +
            "(:year IS NULL OR c.year = :year)")
    List<Car> search(@Param("brand") String brand,
                     @Param("model") String model,
                     @Param("year") Integer year);

    List<Car> findByStatusTrue();
}