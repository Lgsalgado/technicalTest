# Preguntas y Respuestas Técnicas

## 1. ¿Qué índices crearías y por qué?

**R:**
En el contexto de este sistema bancario (PostgreSQL), crearía los siguientes índices:

1.  **Índice UNIQUE en `cuentas(numero_cuenta)`**:
    *   **Por qué**: Es un requisito de negocio que el número de cuenta sea único. Además, es el campo principal de búsqueda para todas las operaciones transaccionales (depósitos, retiros, consultas de saldo). Este índice ya se crea implícitamente al definir la restricción `UNIQUE` en la entidad JPA.
2.  **Índice en `movimientos(cuenta_id, fecha DESC)`**:
    *   **Por qué**: Para optimizar la consulta del historial de movimientos de una cuenta, que es una operación muy frecuente (`GET /cuentas/{numeroCuenta}/movimientos`). Ordenar por fecha descendente ayuda a obtener rápidamente los movimientos más recientes.
3.  **Índice en `movimientos(fecha)`**:
    *   **Por qué**: Para optimizar la generación de reportes por rango de fechas (`/reports`), permitiendo al motor de base de datos filtrar rápidamente los registros dentro del periodo solicitado sin hacer un *full table scan*.
4.  **Índice en `cuentas(client_id)`**:
    *   **Por qué**: Necesario para obtener todas las cuentas asociadas a un cliente específico, operación requerida para el reporte de estado de cuenta consolidado.

## 2. Consulta SQL: Obtener el último saldo de una cuenta a partir de movimientos

**R:**
Si no tuviéramos el campo `saldo` desnormalizado en la tabla `cuentas` (o para auditarlo), podríamos obtener el saldo actual sumando todos los movimientos.

Asumiendo que los débitos se guardan como valores negativos o que se usa una lógica de `CASE`:

```sql
SELECT SUM(
    CASE 
        WHEN tipo = 'CREDITO' THEN monto 
        WHEN tipo = 'DEBITO' THEN -monto 
        ELSE 0 
    END
) as saldo_calculado
FROM movimientos m
JOIN cuentas c ON m.cuenta_id = c.id
WHERE c.numero_cuenta = '12345';
```

Si la tabla `movimientos` guarda el `saldo_resultante` (como se implementó en este proyecto), la consulta para obtener el último saldo es mucho más eficiente:

```sql
SELECT saldo_resultante
FROM movimientos m
JOIN cuentas c ON m.cuenta_id = c.id
WHERE c.numero_cuenta = '12345'
ORDER BY m.fecha DESC, m.id DESC
LIMIT 1;
```

## 3. Decisiones técnicas implementadas

**R:**
1.  **Arquitectura de Microservicios**: Se separó el dominio en `ms-clientes` y `ms-cuentas` para desacoplar el ciclo de vida de desarrollo y despliegue.
2.  **Comunicación Asíncrona (Event-Driven)**: Se utilizó **RabbitMQ** para comunicar cambios en los clientes hacia el microservicio de cuentas. Esto permite que `ms-cuentas` tenga una réplica local de los datos básicos del cliente (ID, Nombre), garantizando que los reportes se puedan generar incluso si `ms-clientes` está caído (resiliencia) y mejorando la latencia (performance).
3.  **API First**: Se definieron los contratos OpenAPI (`.yaml`) antes de codificar. Esto asegura que ambos equipos (frontend/backend o entre microservicios) tengan un contrato claro y estable.
4.  **Programación Reactiva (Spring WebFlux)**: Se eligió para preparar el sistema para alta concurrencia, aunque se adaptó para usar JDBC/JPA de forma segura mediante hilos dedicados (`boundedElastic`), permitiendo escalar mejor en I/O no bloqueante en el futuro si se migra a R2DBC.
5.  **Base de Datos por Servicio**: Cada microservicio tiene su propia base de datos PostgreSQL (`banking_clients` y `banking_accounts`), cumpliendo el patrón *Database per Service* para asegurar encapsulamiento.
6.  **Estrategia de Testing Robusta**: Se implementaron **Pruebas Unitarias** (con Mockito y JUnit 5) para validar la lógica de negocio aislada y **Pruebas de Integración** (con `WebTestClient` y base de datos en memoria/contenedores) para asegurar que los flujos completos (Controller -> Service -> Repository) funcionen correctamente, incluyendo el manejo de excepciones y códigos de estado HTTP.

## 4. Cómo resolvió concurrencia

**R:**
Para evitar inconsistencias de saldo (por ejemplo, dos débitos simultáneos leyendo el mismo saldo inicial y sobrescribiéndose), se implementó **Bloqueo Pesimista (Pessimistic Locking)** en la base de datos.

*   **Implementación**: En el repositorio `AccountRepository`, se definió el método `findByNumeroCuentaForUpdate` anotado con `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
*   **Funcionamiento**: Cuando se inicia una transacción de movimiento, se ejecuta un `SELECT ... FOR UPDATE` sobre el registro de la cuenta. Esto bloquea la fila en la base de datos. Cualquier otra transacción que intente leer o escribir en esa cuenta deberá esperar a que la primera termine (commit o rollback). Esto garantiza la atomicidad y consistencia secuencial de las operaciones sobre el saldo.

## 5. Qué mejorarías en producción

**R:**
1.  **Seguridad**: Implementar OAuth2/OIDC (Keycloak) para autenticación y autorización entre microservicios y hacia el exterior. Actualmente los endpoints son públicos.
2.  **Observabilidad Distribuida**: Integrar herramientas como **Zipkin** o **Jaeger** para trazas distribuidas (tracing) y **Prometheus/Grafana** para métricas, vital para monitorear transacciones que atraviesan múltiples microservicios.
3.  **Manejo de Transacciones Distribuidas (Saga)**: Si una operación de negocio abarcara ambos microservicios de forma crítica (ej. crear cliente y cuenta en un solo paso atómico), implementaría el patrón Saga (Orquestación o Coreografía) para manejar la consistencia eventual y compensaciones.
4.  **Migración a R2DBC**: Dado que se usa WebFlux, migrar de JPA (bloqueante) a R2DBC (reactivo) permitiría aprovechar al 100% el modelo no bloqueante, mejorando el rendimiento bajo carga extrema.
5.  **Circuit Breakers**: Implementar Resilience4j para manejar fallos en la comunicación con RabbitMQ o la base de datos, evitando fallos en cascada.
6.  **Gestión de Secretos**: Usar Vault o AWS Secrets Manager en lugar de tener credenciales en `docker-compose.yml` o `application.yml`.
