package org.example.hwbellspring.dao;

import org.example.hwbellspring.entity.LeasingContract;
import org.example.hwbellspring.entity.Car;
import org.example.hwbellspring.entity.Client;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LeasingContractDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<LeasingContract> rowMapper = (rs, rowNum) -> {
        LeasingContract c = new LeasingContract();
        c.setContractNumber(rs.getInt("contract_number"));
        Car car = new Car();
        car.setVin(rs.getString("car_vin"));
        c.setCar(car);
        Client client = new Client();
        client.setId(rs.getLong("client_id"));
        c.setClient(client);
        c.setMonth(rs.getInt("month"));
        c.setFirstPayment(rs.getBigDecimal("first_payment"));
        c.setMonthlyPayment(rs.getBigDecimal("monthly_payment"));
        c.setPercent(rs.getInt("percent"));
        c.setStatus(rs.getBoolean("status"));
        return c;
    };

    public LeasingContractDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addContract(LeasingContract contract) {
        jdbcTemplate.update("INSERT INTO leasing_contracts " +
                        "(contract_number, car_vin, client_id, month, first_payment, monthly_payment, percent, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                contract.getContractNumber(), contract.getCar().getVin(), contract.getClient().getId(),
                contract.getMonth(), contract.getFirstPayment(), contract.getMonthlyPayment(),
                contract.getPercent(), contract.isStatus());
    }

    public Optional<LeasingContract> findById(int contractNumber) {
        List<LeasingContract> list = jdbcTemplate.query(
                "SELECT * FROM leasing_contracts WHERE contract_number = ?", rowMapper, contractNumber);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public void updateStatus(int contractNumber, boolean status) {
        jdbcTemplate.update("UPDATE leasing_contracts SET status = ? WHERE contract_number = ?", status, contractNumber);
    }

    public List<LeasingContract> findByStatus(boolean status) {
        return jdbcTemplate.query("SELECT * FROM leasing_contracts WHERE status = ?", rowMapper, status);
    }

    public List<LeasingContract> findByClientId(Long clientId) {
        return jdbcTemplate.query("SELECT * FROM leasing_contracts WHERE client_id = ?", rowMapper, clientId);
    }

    public int getNextContractNumber() {
        Integer max = jdbcTemplate.queryForObject("SELECT MAX(contract_number) FROM leasing_contracts", Integer.class);
        return (max == null ? 1 : max + 1);
    }

    public void updateCarStatus(String vin, boolean status) {
        jdbcTemplate.update("UPDATE cars SET status = ? WHERE vin = ?", status, vin);
    }
}
