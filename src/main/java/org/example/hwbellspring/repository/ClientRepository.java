package org.example.hwbellspring.repository;

import org.example.hwbellspring.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByFullNameContainingIgnoreCase(String fullName);
    Optional<Client> findByPassportNumber(String passportNumber);
    Optional<Client> findByPhoneNumber(String phoneNumber);

    @Query("SELECT c FROM Client c WHERE " +
            "(:name IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) OR " +
            "(:passport IS NULL OR c.passportNumber = :passport) OR " +
            "(:phone IS NULL OR c.phoneNumber = :phone)")
    List<Client> search(@Param("name") String name,
                        @Param("passport") String passport,
                        @Param("phone") String phone);
}