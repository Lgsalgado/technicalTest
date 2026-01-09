package com.bank.accounts.unit;

import com.bank.accounts.domain.model.Account;
import com.bank.accounts.domain.model.Movement;
import com.bank.accounts.domain.model.enums.AccountStatus;
import com.bank.accounts.domain.model.enums.MovementType;
import com.bank.accounts.domain.repository.AccountRepository;
import com.bank.accounts.domain.repository.MovementRepository;
import com.bank.accounts.domain.service.MovementServiceImpl;
import com.bank.accounts.model.dto.MovimientoRequest;
import com.bank.accounts.model.dto.MovimientoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovementServiceImplTest {

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private MovementServiceImpl movementService;

    @Test
    void createDebitMovement_shouldSucceed_whenSufficientFunds() {
        Account account = new Account();
        account.setId(1L);
        account.setNumeroCuenta("12345");
        account.setSaldo(BigDecimal.valueOf(1000.0));
        account.setEstado(AccountStatus.ACTIVA);

        MovimientoRequest request = new MovimientoRequest();
        request.setTipo(MovimientoRequest.TipoEnum.DEBITO);
        request.setMonto(100.0);

        Movement savedMovement = new Movement();
        savedMovement.setId(1L);
        savedMovement.setFecha(LocalDateTime.now());
        savedMovement.setTipo(MovementType.DEBITO);
        savedMovement.setMonto(BigDecimal.valueOf(100.0));
        savedMovement.setSaldoResultante(BigDecimal.valueOf(900.0));
        savedMovement.setCuenta(account);

        when(accountRepository.findByNumeroCuentaForUpdate("12345")).thenReturn(Optional.of(account));
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Mono<MovimientoResponse> result = movementService.createMovimiento("12345", request);

        StepVerifier.create(result)
                .expectNextMatches(response -> response.getSaldoResultante() == 900.0)
                .verifyComplete();
    }

    @Test
    void createCreditMovement_shouldSucceed() {
        Account account = new Account();
        account.setId(1L);
        account.setNumeroCuenta("12345");
        account.setSaldo(BigDecimal.valueOf(1000.0));
        account.setEstado(AccountStatus.ACTIVA);

        MovimientoRequest request = new MovimientoRequest();
        request.setTipo(MovimientoRequest.TipoEnum.CREDITO);
        request.setMonto(500.0);

        Movement savedMovement = new Movement();
        savedMovement.setId(1L);
        savedMovement.setFecha(LocalDateTime.now());
        savedMovement.setTipo(MovementType.CREDITO);
        savedMovement.setMonto(BigDecimal.valueOf(500.0));
        savedMovement.setSaldoResultante(BigDecimal.valueOf(1500.0));
        savedMovement.setCuenta(account);

        when(accountRepository.findByNumeroCuentaForUpdate("12345")).thenReturn(Optional.of(account));
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        Mono<MovimientoResponse> result = movementService.createMovimiento("12345", request);

        StepVerifier.create(result)
                .expectNextMatches(response -> response.getSaldoResultante() == 1500.0)
                .verifyComplete();
    }

    @Test
    void createMovement_shouldFail_whenInsufficientFunds() {
        Account account = new Account();
        account.setId(1L);
        account.setNumeroCuenta("12345");
        account.setSaldo(BigDecimal.valueOf(100.0));
        account.setEstado(AccountStatus.ACTIVA);

        MovimientoRequest request = new MovimientoRequest();
        request.setTipo(MovimientoRequest.TipoEnum.DEBITO);
        request.setMonto(200.0);

        when(accountRepository.findByNumeroCuentaForUpdate("12345")).thenReturn(Optional.of(account));

        Mono<MovimientoResponse> result = movementService.createMovimiento("12345", request);

        StepVerifier.create(result)
                .expectErrorMessage("Saldo insuficiente")
                .verify();
    }

    @Test
    void createMovement_shouldFail_whenValueIsZero() {
        MovimientoRequest request = new MovimientoRequest();
        request.setTipo(MovimientoRequest.TipoEnum.DEBITO);
        request.setMonto(0.0);

        Account account = new Account();
        account.setNumeroCuenta("12345");
        account.setEstado(AccountStatus.ACTIVA);
        when(accountRepository.findByNumeroCuentaForUpdate("12345")).thenReturn(Optional.of(account));

        Mono<MovimientoResponse> result = movementService.createMovimiento("12345", request);

        StepVerifier.create(result)
                .expectErrorMessage("El monto debe ser mayor a 0")
                .verify();
    }
    
    @Test
    void createMovement_shouldFail_whenAccountBlocked() {
        MovimientoRequest request = new MovimientoRequest();
        request.setTipo(MovimientoRequest.TipoEnum.DEBITO);
        request.setMonto(100.0);

        Account account = new Account();
        account.setNumeroCuenta("12345");
        account.setEstado(AccountStatus.BLOQUEADA);
        when(accountRepository.findByNumeroCuentaForUpdate("12345")).thenReturn(Optional.of(account));

        Mono<MovimientoResponse> result = movementService.createMovimiento("12345", request);

        StepVerifier.create(result)
                .expectErrorMessage("Cuenta bloqueada")
                .verify();
    }
}
