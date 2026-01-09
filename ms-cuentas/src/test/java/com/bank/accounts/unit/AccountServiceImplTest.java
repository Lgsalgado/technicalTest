package com.bank.accounts.unit;

import com.bank.accounts.domain.model.Account;
import com.bank.accounts.domain.model.enums.AccountStatus;
import com.bank.accounts.domain.model.enums.AccountType;
import com.bank.accounts.domain.repository.AccountRepository;
import com.bank.accounts.domain.service.AccountServiceImpl;
import com.bank.accounts.model.dto.CuentaRequest;
import com.bank.accounts.model.dto.CuentaResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void createCuenta_shouldReturnCuentaResponse() {
        CuentaRequest request = new CuentaRequest();
        request.setNumeroCuenta("12345");
        request.setTipo(CuentaRequest.TipoEnum.AHORROS);
        request.setSaldo(1000.0);
        request.setEstado(CuentaRequest.EstadoEnum.ACTIVA);
        request.setClientId(1L);

        Account savedAccount = new Account();
        savedAccount.setId(1L);
        savedAccount.setNumeroCuenta("12345");
        savedAccount.setTipo(AccountType.AHORROS);
        savedAccount.setSaldo(BigDecimal.valueOf(1000.0));
        savedAccount.setEstado(AccountStatus.ACTIVA);
        savedAccount.setFechaCreacion(LocalDate.now());
        savedAccount.setClientId(1L);

        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        Mono<CuentaResponse> result = accountService.createCuenta(request);

        StepVerifier.create(result)
                .expectNextMatches(response -> response.getNumeroCuenta().equals("12345"))
                .verifyComplete();
    }

    @Test
    void getCuentaByNumero_shouldReturnCuenta() {
        Account account = new Account();
        account.setId(1L);
        account.setNumeroCuenta("12345");
        account.setTipo(AccountType.AHORROS);
        account.setSaldo(BigDecimal.valueOf(1000.0));
        account.setEstado(AccountStatus.ACTIVA);
        account.setFechaCreacion(LocalDate.now());
        account.setClientId(1L);

        when(accountRepository.findByNumeroCuenta("12345")).thenReturn(Optional.of(account));

        Mono<CuentaResponse> result = accountService.getCuentaByNumero("12345");

        StepVerifier.create(result)
                .expectNextMatches(response -> response.getNumeroCuenta().equals("12345"))
                .verifyComplete();
    }

    @Test
    void getCuentaByNumero_shouldFail_whenNotFound() {
        when(accountRepository.findByNumeroCuenta("999")).thenReturn(Optional.empty());

        Mono<CuentaResponse> result = accountService.getCuentaByNumero("999");

        StepVerifier.create(result)
                .expectErrorMessage("Cuenta no encontrada: 999")
                .verify();
    }
}
