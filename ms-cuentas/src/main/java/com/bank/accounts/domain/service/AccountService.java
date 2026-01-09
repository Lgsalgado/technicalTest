package com.bank.accounts.domain.service;

import com.bank.accounts.model.dto.CuentaRequest;
import com.bank.accounts.model.dto.CuentaResponse;
import reactor.core.publisher.Mono;

public interface AccountService {
    Mono<CuentaResponse> createCuenta(CuentaRequest request);
    Mono<CuentaResponse> getCuentaByNumero(String numeroCuenta);
}
