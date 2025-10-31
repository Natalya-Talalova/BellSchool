package org.example.hwbellspring.dao;

import org.example.hwbellspring.entity.Client;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClientDao {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Client> rowMapper = (rs, rowNum) -> {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setFullName(rs.getString("full_name"));
        c.setPassportNumber(rs.getString("passport_number"));
        c.setPhoneNumber(rs.getString("phone_number"));
        return c;
    };

    public ClientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addClient(Client client) {
        jdbcTemplate.update("INSERT INTO clients (full_name, passport_number, phone_number) VALUES (?, ?, ?)",
                client.getFullName(), client.getPassportNumber(), client.getPhoneNumber());
    }

    public List<Client> findAll() {
        return jdbcTemplate.query("SELECT * FROM clients", rowMapper);
    }

    public List<Client> search(String fullName, String passport, String phone) {
        String sql = "SELECT * FROM clients WHERE 1=1";
        if (fullName != null) sql += " AND full_name LIKE '%" + fullName + "%'";
        if (passport != null) sql += " AND passport_number = '" + passport + "'";
        if (phone != null) sql += " AND phone_number = '" + phone + "'";
        return jdbcTemplate.query(sql, rowMapper);
    }
}
