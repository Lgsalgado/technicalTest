package com.bank.accounts.integration;

import com.bank.accounts.controller.AccountController;
import com.bank.accounts.controller.MovementController;
import com.bank.accounts.domain.service.AccountService;
import com.bank.accounts.domain.service.MovementService;
import com.bank.accounts.exception.GlobalExceptionHandler;
import com.bank.accounts.model.dto.CuentaRequest;
import com.bank.accounts.model.dto.CuentaResponse;
import com.bank.accounts.model.dto.MovimientoRequest;
import com.bank.accounts.model.dto.MovimientoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = {AccountController.class, MovementController.class})
@ContextConfiguration(classes = {AccountController.class, MovementController.class, GlobalExceptionHandler.class})
class AccountFlowIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private AccountService accountService;

    @MockBean
    private MovementService movementService;

    @Test
    void createAccountAndMovements_shouldWork() {
        CuentaRequest accountRequest = new CuentaRequest();
        accountRequest.setNumeroCuenta("12345");
        accountRequest.setTipo(CuentaRequest.TipoEnum.AHORROS);
        accountRequest.setSaldo(1000.0);
        accountRequest.setEstado(CuentaRequest.EstadoEnum.ACTIVA);
        accountRequest.setClientId(1L);

        CuentaResponse accountResponse = new CuentaResponse();
        accountResponse.setId(1L);
        accountResponse.setNumeroCuenta("12345");
        accountResponse.setSaldo(1000.0);

        when(accountService.createCuenta(any(CuentaRequest.class))).thenReturn(Mono.just(accountResponse));

        webTestClient.post().uri("/cuentas")
                .body(Mono.just(accountRequest), CuentaRequest.class)
                .exchange()
                .expectStatus().isCreated();

        MovimientoRequest creditRequest = new MovimientoRequest();
        creditRequest.setTipo(MovimientoRequest.TipoEnum.CREDITO);
        creditRequest.setMonto(500.0);

        MovimientoResponse creditResponse = new MovimientoResponse();
        creditResponse.setSaldoResultante(1500.0);

        when(movementService.createMovimiento(eq("12345"), any(MovimientoRequest.class))).thenReturn(Mono.just(creditResponse));

        webTestClient.post().uri("/cuentas/12345/movimientos")
                .body(Mono.just(creditRequest), MovimientoRequest.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.saldoResultante").isEqualTo(1500.0);
    }

    @Test
    void createMovement_shouldFail_whenInsufficientFunds() {
        MovimientoRequest debitRequest = new MovimientoRequest();
        debitRequest.setTipo(MovimientoRequest.TipoEnum.DEBITO);
        debitRequest.setMonto(2000.0);

        when(movementService.createMovimiento(eq("12345"), any(MovimientoRequest.class)))
                .thenReturn(Mono.error(new RuntimeException("Saldo insuficiente")));

        webTestClient.post().uri("/cuentas/12345/movimientos")
                .body(Mono.just(debitRequest), MovimientoRequest.class)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void createAccount_shouldFail_whenValidationFails() {
        CuentaRequest invalidRequest = new CuentaRequest();

        webTestClient.post().uri("/cuentas")
                .body(Mono.just(invalidRequest), CuentaRequest.class)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("Validation error");
    }

    @Test
    void createAccount_shouldFail_whenInputIsInvalid() {
        webTestClient.post().uri("/cuentas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{ \"numeroCuenta\": }")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("Invalid input");
    }

    @Test
    void createAccount_shouldFail_whenUnexpectedErrorOccurs() {
        CuentaRequest request = new CuentaRequest();
        request.setNumeroCuenta("12345");
        request.setTipo(CuentaRequest.TipoEnum.AHORROS);
        request.setSaldo(1000.0);
        request.setEstado(CuentaRequest.EstadoEnum.ACTIVA);
        request.setClientId(1L);

        when(accountService.createCuenta(any(CuentaRequest.class)))
                .thenReturn(Mono.error(new RuntimeException("Unexpected database error")));

        webTestClient.post().uri("/cuentas")
                .body(Mono.just(request), CuentaRequest.class)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.error").isEqualTo("Unexpected database error");
    }
}
