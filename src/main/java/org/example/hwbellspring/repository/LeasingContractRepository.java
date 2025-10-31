package org.example.hwbellspring.repository;

import org.example.hwbellspring.entity.LeasingContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface LeasingContractRepository extends JpaRepository<LeasingContract, Integer> {

    List<LeasingContract> findByStatusTrue();
    List<LeasingContract> findByClientId(Long clientId);
    List<LeasingContract> findByCarVin(String vin);
}