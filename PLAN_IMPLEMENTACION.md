# Análisis y Plan para Tarea 2: CICLO TDD Y GIT

## Análisis del Proyecto
He revisado las clases principales del proyecto. Actualmente, tenemos un backend Spring Boot que maneja la entidad `Pedido` a través de capas:
1. **Modelo**: `Pedido` con atributos como `id`, `cliente`, `total` y `estado`.
2. **Repositorio**: `PedidoRepository` (extiende `JpaRepository`).
3. **Servicio**: `PedidoService`, que hasta el momento solo lee datos (`obtenerPorEstado`).
4. **Pruebas**: Se han implementado pruebas en base al patrón **AAA** aislando la base de datos (`@DataJpaTest`) y aislando la capa web (`@WebMvcTest`).

## Análisis de `nuevasintrucciones.txt`
El documento requiere realizar un **ejercicio de diseño Test-First** (preparatorio, sin escribir código de producción) para un nuevo requerimiento: añadir el método `cancelarPedido(Long id)` a `PedidoService`.

A continuación, te presento mi propuesta para completar las tres partes del documento para tu revisión.

## Propuesta de Respuestas (Para tu aprobación)

### Parte 1: Diseño de casos de prueba (Test-First)
Propongo los siguientes 6 casos de prueba (5 requeridos + 1 caso límite extra):

| N° | Escenario | Arrange (precondición) | Act (acción) | Assert (resultado esperado) |
|---|---|---|---|---|
| 1 | **Caso feliz (Pendiente)** | Existe un Pedido con id=1 y estado PENDIENTE | Se llama a `cancelarPedido(1)` | El pedido cambia a estado CANCELADO |
| 2 | **Caso feliz (Pagado)** | Existe un Pedido con id=2 y estado PAGADO | Se llama a `cancelarPedido(2)` | El pedido cambia a estado CANCELADO |
| 3 | **Caso de error (Enviado)** | Existe un Pedido con id=3 y estado ENVIADO | Se llama a `cancelarPedido(3)` | Se lanza una Excepción (ej: `IllegalStateException`) |
| 4 | **Caso de error (No existe)** | No existe ningún pedido con id=99 en la BD | Se llama a `cancelarPedido(99)` | Se lanza una Excepción (ej: `EntityNotFoundException`) |
| 5 | **Caso de error (Ya cancelado)** | Existe un Pedido con id=4 y estado CANCELADO | Se llama a `cancelarPedido(4)` | Se lanza una Excepción indicando que ya estaba cancelado |
| 6 | **Caso límite (Id Nulo)** | El sistema recibe una solicitud sin ID | Se llama a `cancelarPedido(null)` | Se lanza `IllegalArgumentException` (Id no puede ser nulo) |

> [!TIP]
> El caso #6 es el caso límite (edge case) que no estaba explícitamente en el enunciado pero es fundamental para proteger el código de un `NullPointerException`.

### Parte 2: De un caso a código RED
Elegí el caso de error de intentar cancelar un pedido `ENVIADO` (Caso #3) porque representa una regla de negocio crítica.

```java
@Test
void should_throw_exception_when_canceling_pedido_enviado() {
    // Arrange
    Long pedidoId = 1L;
    Pedido pedidoEnviado = new Pedido("Ana", 100.0, "ENVIADO");
    // Simulamos que el repositorio encuentra y devuelve el pedido enviado
    given(pedidoRepository.findById(pedidoId)).willReturn(Optional.of(pedidoEnviado));

    // Act & Assert
    // Se utiliza assertThrows o assertThatThrownBy de AssertJ
    assertThatThrownBy(() -> pedidoService.cancelarPedido(pedidoId))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Un pedido ENVIADO no puede cancelarse");
}
```

### Parte 3: Planificación del flujo Git bajo TDD
Aquí está la secuencia lógica de comandos Git siguiendo la metodología TDD:

```bash
git checkout -b feature/cancelar-pedido
 
# Commit 1 (RED):
git commit -m "red: test for cancelarPedido business rules and edge cases"
 
# Commit 2 (GREEN):
git commit -m "green: implement cancelarPedido to pass all validations"
 
# Commit 3 (REFACTOR):
git commit -m "refactor: extract validation logic and improve error messages"
```

**Frase explicativa sobre los commits:**
*"Hacer un solo commit gigante al final rompe la filosofía de pasos pequeños ('baby steps') de TDD, dificulta identificar qué cambio específico introdujo un error en caso de fallo y elimina el historial de cómo evolucionó el código desde la prueba hasta su implementación óptima."*

---

> [!IMPORTANT]
> **Por favor, revisa esta propuesta.** Si estás de acuerdo, podemos proceder a guardar estas respuestas en un documento de texto final, o si quieres hacer algún cambio en los escenarios, en el nombre de las ramas o en el código de prueba, házmelo saber. No realizaré ninguna acción adicional hasta que me lo apruebes.
