package com.bank.accounts.domain.service;

import com.bank.accounts.model.dto.MovimientoRequest;
import com.bank.accounts.model.dto.MovimientoResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovementService {
    Flux<MovimientoResponse> getMovimientosByCuenta(String numeroCuenta);
    Mono<MovimientoResponse> createMovimiento(String numeroCuenta, MovimientoRequest request);
}
