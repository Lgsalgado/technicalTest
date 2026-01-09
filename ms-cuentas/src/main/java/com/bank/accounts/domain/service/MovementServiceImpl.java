package com.bank.accounts.domain.service;

import com.bank.accounts.domain.model.Account;
import com.bank.accounts.domain.model.Movement;
import com.bank.accounts.domain.model.enums.AccountStatus;
import com.bank.accounts.domain.model.enums.MovementType;
import com.bank.accounts.domain.repository.AccountRepository;
import com.bank.accounts.domain.repository.MovementRepository;
import com.bank.accounts.model.dto.MovimientoRequest;
import com.bank.accounts.model.dto.MovimientoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public Flux<MovimientoResponse> getMovimientosByCuenta(String numeroCuenta) {
        return Mono.fromCallable(() -> movementRepository.findByCuenta_NumeroCuenta(numeroCuenta))
                .flatMapMany(Flux::fromIterable)
                .map(this::convertToResponse)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<MovimientoResponse> createMovimiento(String numeroCuenta, MovimientoRequest request) {
        return Mono.fromCallable(() -> {
            Account account = accountRepository.findByNumeroCuentaForUpdate(numeroCuenta)
                    .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

            if (account.getEstado() == AccountStatus.BLOQUEADA) {
                throw new RuntimeException("Cuenta bloqueada");
            }

            BigDecimal monto = BigDecimal.valueOf(request.getMonto());
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("El monto debe ser mayor a 0");
            }

            BigDecimal saldoActual = account.getSaldo();
            BigDecimal nuevoSaldo;
            MovementType tipo = MovementType.valueOf(request.getTipo().getValue());

            if (tipo == MovementType.DEBITO) {
                if (saldoActual.compareTo(monto) < 0) {
                    throw new RuntimeException("Saldo insuficiente");
                }
                nuevoSaldo = saldoActual.subtract(monto);
            } else {
                nuevoSaldo = saldoActual.add(monto);
            }

            account.setSaldo(nuevoSaldo);
            accountRepository.save(account);

            Movement movement = new Movement();
            movement.setFecha(LocalDateTime.now());
            movement.setTipo(tipo);
            movement.setMonto(monto);
            movement.setSaldoResultante(nuevoSaldo);
            movement.setCuenta(account);
            
            return convertToResponse(movementRepository.save(movement));
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private MovimientoResponse convertToResponse(Movement movement) {
        MovimientoResponse response = new MovimientoResponse();
        response.setId(movement.getId());
        response.setFecha(movement.getFecha().atOffset(ZoneOffset.UTC));
        response.setTipo(MovimientoResponse.TipoEnum.fromValue(movement.getTipo().name()));
        response.setMonto(movement.getMonto().doubleValue());
        response.setSaldoResultante(movement.getSaldoResultante().doubleValue());
        response.setNumeroCuenta(movement.getCuenta().getNumeroCuenta());
        return response;
    }
}
