package org.example.hwbellspring.dao;

import org.example.hwbellspring.entity.Payment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PaymentDao {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Payment> rowMapper = (rs, rowNum) -> {
        Payment p = new Payment();
        p.setContractNumber(rs.getInt("contract_number"));
        p.setPaymentNumber(rs.getInt("payment_number"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setStatus(rs.getBoolean("status"));
        return p;
    };

    public PaymentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addPayment(Payment payment) {
        jdbcTemplate.update("INSERT INTO payments (contract_number, payment_number, amount, status) VALUES (?, ?, ?, ?)",
                payment.getContractNumber(), payment.getPaymentNumber(), payment.getAmount(), payment.isStatus());
    }

    public List<Payment> findByContractNumber(int contractNumber) {
        return jdbcTemplate.query("SELECT * FROM payments WHERE contract_number = ?", rowMapper, contractNumber);
    }

    public void markAsPaid(int contractNumber, int paymentNumber) {
        jdbcTemplate.update("UPDATE payments SET status = true WHERE contract_number = ? AND payment_number = ?", contractNumber, paymentNumber);
    }
}
