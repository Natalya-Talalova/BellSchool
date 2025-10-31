package org.example.hwbellspring.dao;

import org.example.hwbellspring.entity.Car;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CarDao {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Car> rowMapper = (rs, rowNum) -> {
        Car car = new Car();
        car.setVin(rs.getString("vin"));
        car.setBrand(rs.getString("brand"));
        car.setModel(rs.getString("model"));
        car.setYear(rs.getInt("year"));
        car.setPrice(rs.getBigDecimal("price"));
        car.setStatus(rs.getBoolean("status"));
        return car;
    };

    public CarDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addCar(Car car) {
        jdbcTemplate.update("INSERT INTO cars (vin, brand, model, year, price, status) VALUES (?, ?, ?, ?, ?, ?)",
                car.getVin(), car.getBrand(), car.getModel(), car.getYear(), car.getPrice(), car.isStatus());
    }

    public Car findByVin(String vin) {
        List<Car> cars = jdbcTemplate.query("SELECT * FROM cars WHERE vin = ?", rowMapper, vin);
        return cars.isEmpty() ? null : cars.get(0);
    }

    public List<Car> findAll() {
        return jdbcTemplate.query("SELECT * FROM cars", rowMapper);
    }

    public List<Car> findAvailable() {
        return jdbcTemplate.query("SELECT * FROM cars WHERE status = true", rowMapper);
    }

    public List<Car> search(String brand, String model, Integer year) {
        String sql = "SELECT * FROM cars WHERE 1=1";
        if (brand != null) sql += " AND brand = '" + brand + "'";
        if (model != null) sql += " AND model = '" + model + "'";
        if (year != null) sql += " AND year = " + year;
        return jdbcTemplate.query(sql, rowMapper);
    }

    public void updateStatus(String vin, boolean status) {
        jdbcTemplate.update("UPDATE cars SET status = ? WHERE vin = ?", status, vin);
    }
}
