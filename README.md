# Práctica de Laboratorio: Pruebas Unitarias AAA en Spring Boot

Este proyecto es una aplicación web backend desarrollada en Java utilizando Spring Boot. Forma parte de la práctica de laboratorio sobre los fundamentos y principios **AAA (Arrange - Act - Assert)** aplicados a pruebas unitarias en repositorios y controladores REST.

## Tecnologías Utilizadas

- **Java 17+**
- **Spring Boot** (Web, Data JPA, Test)
- **H2 Database** (Base de datos en memoria para pruebas y desarrollo)
- **Maven** (Gestor de dependencias)
- **JUnit 5 y Mockito** (Frameworks de pruebas)

## Estructura del Proyecto

El dominio principal de trabajo es la entidad `Pedido`. La arquitectura sigue el patrón estándar de N capas:

1. **Modelo (`/model`)**: Entidad `Pedido` con sus atributos (id, cliente, total, estado).
2. **Repositorio (`/repository`)**: `PedidoRepository` extiende `JpaRepository` e incluye una consulta personalizada (`findByEstado`).
3. **Servicio (`/service`)**: `PedidoService` que contiene la lógica de negocio y se comunica con el repositorio.
4. **Controlador (`/controller`)**: `PedidoController` que expone un endpoint REST (`GET /api/pedidos?estado=...`) utilizando el servicio.

## Pruebas Unitarias (Metodología AAA)

El proyecto incluye dos suites principales de pruebas donde se identifica explícitamente el patrón **Arrange, Act, Assert**:

- **`PedidoRepositoryTest`**: Prueba enfocada a la capa de persistencia mediante `@DataJpaTest`. Verifica que las consultas a la base de datos H2 (en memoria) retornen los resultados esperados.
- **`PedidoControllerTest`**: Prueba enfocada a la capa web utilizando `@WebMvcTest` y `@MockitoBean` (sustituto moderno de `@MockBean`). Simula el comportamiento del `PedidoService` a través de Mockito para probar exclusivamente la respuesta HTTP y el JSON generado sin acceder a la base de datos real.

## Ejecución

Para iniciar la aplicación de forma local:

```bash
./mvnw spring-boot:run
```

Para ejecutar toda la suite de pruebas unitarias:

```bash
./mvnw test
```
