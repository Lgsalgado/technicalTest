package com.bank.accounts.domain.repository;

import com.bank.accounts.domain.model.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {
    List<Movement> findByCuenta_IdAndFechaBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate);
    List<Movement> findByCuenta_NumeroCuenta(String numeroCuenta);
}
