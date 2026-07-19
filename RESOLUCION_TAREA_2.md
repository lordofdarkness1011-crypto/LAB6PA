# Tarea 2: CICLO TDD Y GIT - Resolución

## Parte 1: Diseño de casos de prueba (Test-First)

A continuación, se presentan los escenarios de prueba diseñados para el método `cancelarPedido()`, aplicando la metodología AAA.

| N° | Escenario | Arrange (precondición) | Act (acción) | Assert (resultado esperado) |
|---|---|---|---|---|
| 1 | Caso feliz | Existe un Pedido con id=1 y estado PENDIENTE | Se llama a `cancelarPedido(1)` | El pedido cambia a estado CANCELADO |
| 2 | Caso feliz | Existe un Pedido con id=2 y estado PAGADO | Se llama a `cancelarPedido(2)` | El pedido cambia a estado CANCELADO |
| 3 | Caso de error (No cancelable) | Existe un Pedido con id=3 y estado ENVIADO | Se llama a `cancelarPedido(3)` | Lanza Excepción (`IllegalStateException`) con mensaje "No se puede cancelar un pedido ENVIADO" |
| 4 | Caso de error (No existe) | No existe ningún pedido con id=99 | Se llama a `cancelarPedido(99)` | Lanza Excepción (`EntityNotFoundException`) con mensaje "Pedido no encontrado" |
| 5 | Caso de error (Ya cancelado) | Existe un Pedido con id=4 y estado CANCELADO | Se llama a `cancelarPedido(4)` | Lanza Excepción (`IllegalStateException`) con mensaje "El pedido ya está CANCELADO" |
| 6 | Caso límite (Input inválido) | Se recibe un id nulo desde la petición | Se llama a `cancelarPedido(null)` | Lanza Excepción (`IllegalArgumentException`) con mensaje "El id no puede ser nulo" |


## Parte 2: De un caso a código RED

El siguiente código representa la fase RED para el Caso #3 (intentar cancelar un pedido que ya está ENVIADO), el cual se considera crítico para evitar problemas logísticos.

```java
@Test
void should_throw_exception_when_canceling_pedido_enviado() {
    // Arrange: preparamos un pedido en estado ENVIADO
    Long pedidoId = 1L;
    Pedido pedidoEnviado = new Pedido("Ana", 100.0, "ENVIADO");
    
    // Simulamos que el repositorio devuelve este pedido al buscar por su ID
    given(pedidoRepository.findById(pedidoId)).willReturn(Optional.of(pedidoEnviado));

    // Act & Assert: verificamos que al intentar cancelarlo, lance la excepción correcta
    assertThatThrownBy(() -> pedidoService.cancelarPedido(pedidoId))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("No se puede cancelar un pedido ENVIADO");
}
```


## Parte 3: Planificación del flujo Git bajo TDD

Planificación de los comandos y mensajes en Git para implementar la funcionalidad `cancelarPedido()` siguiendo el ciclo TDD.

```bash
git checkout -b feature/cancelar-pedido
 
# Commit 1 (RED):
git commit -m "red: test for cancelarPedido business rules and edge cases"
 
# Commit 2 (GREEN):
git commit -m "green: implement cancelarPedido logic to pass all validations"
 
# Commit 3 (REFACTOR):
git commit -m "refactor: extract validation logic and improve error messages"
```

**Explicación de la importancia de los commits pequeños:**
Un commit gigante al final rompe la filosofía de pasos pequeños (*baby steps*) de TDD, dificulta identificar qué cambio específico introdujo un error si algo falla en el futuro, y elimina por completo el historial semántico del proceso (escribir prueba -> hacerla pasar -> limpiar código).
