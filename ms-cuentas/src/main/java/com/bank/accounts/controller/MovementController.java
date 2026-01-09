package com.bank.accounts.controller;

import com.bank.accounts.controller.api.MovimientosApi;
import com.bank.accounts.domain.service.MovementService;
import com.bank.accounts.model.dto.MovimientoRequest;
import com.bank.accounts.model.dto.MovimientoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class MovementController implements MovimientosApi {

    private final MovementService movementService;

    @Override
    public Mono<ResponseEntity<Flux<MovimientoResponse>>> getMovimientosByCuenta(String numeroCuenta, ServerWebExchange exchange) {
        return Mono.just(ResponseEntity.ok(movementService.getMovimientosByCuenta(numeroCuenta)));
    }

    @Override
    public Mono<ResponseEntity<MovimientoResponse>> createMovimiento(String numeroCuenta, Mono<MovimientoRequest> movimientoRequest, ServerWebExchange exchange) {
        return movimientoRequest
                .flatMap(request -> movementService.createMovimiento(numeroCuenta, request))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }
}
