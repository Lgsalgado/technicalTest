package com.bank.accounts.controller;

import com.bank.accounts.controller.api.CuentasApi;
import com.bank.accounts.domain.service.AccountService;
import com.bank.accounts.model.dto.CuentaRequest;
import com.bank.accounts.model.dto.CuentaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class AccountController implements CuentasApi {

    private final AccountService accountService;

    @Override
    public Mono<ResponseEntity<CuentaResponse>> createCuenta(Mono<CuentaRequest> cuentaRequest, ServerWebExchange exchange) {
        return cuentaRequest
                .flatMap(accountService::createCuenta)
                .map(cuenta -> ResponseEntity.status(HttpStatus.CREATED).body(cuenta));
    }

    @Override
    public Mono<ResponseEntity<CuentaResponse>> getCuentaByNumero(String numeroCuenta, ServerWebExchange exchange) {
        return accountService.getCuentaByNumero(numeroCuenta)
                .map(ResponseEntity::ok);
    }
}
