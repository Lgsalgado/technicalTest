package com.bank.accounts.domain.service;

import com.bank.accounts.domain.model.Account;
import com.bank.accounts.domain.model.enums.AccountStatus;
import com.bank.accounts.domain.model.enums.AccountType;
import com.bank.accounts.domain.repository.AccountRepository;
import com.bank.accounts.model.dto.CuentaRequest;
import com.bank.accounts.model.dto.CuentaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public Mono<CuentaResponse> createCuenta(CuentaRequest request) {
        return Mono.fromCallable(() -> {
            Account account = new Account();
            account.setNumeroCuenta(request.getNumeroCuenta());
            account.setTipo(AccountType.valueOf(request.getTipo().getValue()));
            account.setSaldo(BigDecimal.valueOf(request.getSaldo()));
            account.setEstado(AccountStatus.valueOf(request.getEstado().getValue()));
            account.setClientId(request.getClientId());
            account.setFechaCreacion(LocalDate.now());
            
            return convertToResponse(accountRepository.save(account));
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<CuentaResponse> getCuentaByNumero(String numeroCuenta) {
        return Mono.fromCallable(() -> accountRepository.findByNumeroCuenta(numeroCuenta)
                .map(this::convertToResponse)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + numeroCuenta)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private CuentaResponse convertToResponse(Account account) {
        CuentaResponse response = new CuentaResponse();
        response.setId(account.getId());
        response.setNumeroCuenta(account.getNumeroCuenta());
        response.setTipo(CuentaResponse.TipoEnum.fromValue(account.getTipo().name()));
        response.setSaldo(account.getSaldo().doubleValue());
        response.setEstado(CuentaResponse.EstadoEnum.fromValue(account.getEstado().name()));
        response.setFechaCreacion(account.getFechaCreacion());
        response.setClientId(account.getClientId());
        return response;
    }
}
