# Prueba Técnica

Este repositorio contiene la solución a la prueba técnica de arquitectura de microservicios para el sistema bancario, utilizando una arquitectura orientada a eventos y despliegue en contenedores.

## 🚀 Tecnologías Utilizadas

*   **Lenguaje**: Java 21
*   **Framework**: Spring Boot 3.3.1 (Spring WebFlux)
*   **Base de Datos**: PostgreSQL 13
*   **Mensajería Asincrónica**: RabbitMQ 3 (Management)
*   **Contenedores**: Docker & Docker Compose
*   **Documentación API**: OpenAPI 3.0 (Swagger)
*   **Pruebas**: JUnit 5, Mockito, Reactor Test
*   **Calidad de Código**: JaCoCo (Cobertura), PITest (Mutación)
*   **Herramientas**: Lombok, Gradle 8.8

##  Arquitectura

La solución se divide en dos microservicios independientes que se comunican de forma asincrónica para garantizar desacoplamiento, resiliencia y escalabilidad.

1.  **ms-clientes**:
    *   Gestiona la información de Clientes y Personas.
    *   Actúa como **Productor** de eventos: Cuando se crea o actualiza un cliente, publica un mensaje en RabbitMQ.
2.  **ms-cuentas**:
    *   Gestiona Cuentas y Movimientos.
    *   Actúa como **Consumidor** de eventos: Escucha los cambios en clientes y mantiene una réplica local de los datos necesarios (ID y Nombre) para optimizar la generación de reportes sin llamadas síncronas.
    *   **Manejo de Concurrencia**: Implementa **Bloqueo Pesimista (Pessimistic Locking)** en la base de datos para garantizar la consistencia del saldo ante transacciones simultáneas.

## 📋 Información General de la Implementación

Esta solución abarca los siguientes aspectos técnicos y funcionales:

*   **Arquitectura de Microservicios**: Separación clara de responsabilidades entre `ms-clientes` y `ms-cuentas`.
*   **Comunicación Asíncrona**: Implementación del patrón de eventos utilizando RabbitMQ para la sincronización de datos entre servicios.
*   **Programación Reactiva**: Uso de Spring WebFlux (`Mono`, `Flux`) para un manejo eficiente de recursos y concurrencia.
*   **Persistencia de Datos**: Bases de datos PostgreSQL independientes para cada microservicio, gestionadas con Spring Data JPA/Hibernate.
*   **Contenerización**: Orquestación completa del entorno (Apps, BD, RabbitMQ) mediante Docker y Docker Compose.
*   **Diseño API First**: Definición de contratos con OpenAPI (`openapi.yaml`) antes de la implementación.
*   **Calidad y Pruebas**:
    *   Pruebas unitarias y de integración con WebTestClient.
    *   Análisis de cobertura con JaCoCo.
    *   Pruebas de mutación con PITest para asegurar la robustez de los tests.
*   **Manejo de Errores**: Gestión centralizada de excepciones (`GlobalExceptionHandler`) con respuestas estandarizadas en español.
*   **Funcionalidad Core**: Gestión completa de Cuentas y Movimientos, incluyendo validaciones de negocio (saldos, estados) y generación de reportes.

## 📂 Entregables

Todos los artefactos solicitados se encuentran en la carpeta `entregables/` de este repositorio:

*   📄 **Especificación OPENAPI**: `ms-clientes-openapi.yaml` y `ms-cuentas-openapi.yaml`.
*   🗄️ **Script Base de Datos**: `BaseDatos.sql` (en la raíz).
## 🛠️ Instrucciones de Ejecución

### Pre-requisitos
*   Docker y Docker Compose instalados.
*   Java 21 (Opcional, solo para desarrollo local).

### Despliegue Rápido (Docker)

1.  **Clonar el repositorio**:
    ```bash
    git clone https://github.com/Lgsalgado/technicalTest.git
    cd technicalTest
    ```

2.  **Construir y Levantar**:
    ```bash
    # Generar los JARs (omitiendo tests para rapidez)
    ./gradlew clean build -x test
    
    # Levantar contenedores
    docker-compose up --build -d
    ```

3.  **Verificar**:
    *   **ms-clientes**: http://localhost:8081
    *   **ms-cuentas**: http://localhost:8082
    *   **RabbitMQ**: http://localhost:15672 (guest/guest)

### Ejecución de Pruebas

*   **Pruebas Unitarias e Integración**:
    ```bash
    ./gradlew test
    ```
*   **Reporte de Cobertura (JaCoCo)**:
    ```bash
    ./gradlew jacocoTestReport
    # Reportes en: ms-*/build/reports/jacoco/test/html/index.html
    ```
*   **Pruebas de Mutación (PITest)**:
    ```bash
    ./gradlew pitest
    # Reportes en: ms-*/build/reports/pitest/index.html
    ```

## 📝 Endpoints Principales

### Clientes (Puerto 8081)
*   `POST /api/v1/customers`: Crear cliente.
*   `GET /api/v1/customers`: Listar clientes.

### Cuentas y Movimientos (Puerto 8082)
*   `POST /cuentas`: Crear cuenta.
*   `GET /cuentas/{numeroCuenta}`: Obtener información de una cuenta.
*   `POST /cuentas/{numeroCuenta}/movimientos`: Realizar movimiento (Débito/Crédito).
*   `GET /cuentas/{numeroCuenta}/movimientos`: Obtener historial de movimientos.
*   `GET /reports`: Generar reporte de estado de cuenta por rango de fechas.
