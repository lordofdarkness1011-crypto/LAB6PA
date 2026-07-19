# Código Fuente del Proyecto - Práctica de Laboratorio

Este documento recopila todas las clases y pruebas unitarias relevantes del proyecto, organizado por capas. Puede ser utilizado como anexo o referencia para estructurar tu informe final.

---

## 1. Capa de Dominio (Modelo)

### `Pedido.java`
Esta clase representa la entidad principal del negocio mapeada a la base de datos mediante JPA.

```java
package com.espe.laboratorio.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cliente;
    private Double total;
    private String estado; // PENDIENTE, PAGADO, ENVIADO

    public Pedido() {
    }

    public Pedido(Long id, String cliente, Double total, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    public Pedido(String cliente, Double total, String estado) {
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }

    // Getters y Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
```

---

## 2. Capa de Persistencia (Repositorio)

### `PedidoRepository.java`
Interfaz de Spring Data JPA que maneja las operaciones de base de datos para la entidad `Pedido`.

```java
package com.espe.laboratorio.repository;

import com.espe.laboratorio.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByEstado(String estado);
}
```

### `PedidoRepositoryTest.java` (Prueba Unitaria)
Prueba de integración ligera que utiliza base de datos en memoria (H2) aislando la capa de persistencia.

```java
package com.espe.laboratorio.repository;

import com.espe.laboratorio.model.Pedido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PedidoRepositoryTest {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Test
    void should_find_pedidos_by_estado() {
        // Arrange: guarda 2 pedidos PENDIENTE y 1 pedido PAGADO
        pedidoRepository.save(new Pedido("Juan", 150.0, "PENDIENTE"));
        pedidoRepository.save(new Pedido("Maria", 250.0, "PENDIENTE"));
        pedidoRepository.save(new Pedido("Pedro", 300.0, "PAGADO"));

        // Act: invoca pedidoRepository.findByEstado("PENDIENTE")
        List<Pedido> pendientes = pedidoRepository.findByEstado("PENDIENTE");

        // Assert: verifica que el resultado contenga exactamente 2 pedidos
        assertThat(pendientes).hasSize(2);
        assertThat(pendientes).extracting(Pedido::getEstado).containsOnly("PENDIENTE");
    }
}
```

---

## 3. Capa de Negocio (Servicio)

### `PedidoService.java`
Clase de servicio que encapsula la lógica de negocio y consume el repositorio.

```java
package com.espe.laboratorio.service;

import com.espe.laboratorio.model.Pedido;
import com.espe.laboratorio.repository.PedidoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public List<Pedido> obtenerPorEstado(String estado) {
        return pedidoRepository.findByEstado(estado);
    }
}
```

---

## 4. Capa Web (Controlador)

### `PedidoController.java`
Expone la API RESTful para ser consumida por los clientes web/móviles.

```java
package com.espe.laboratorio.controller;

import com.espe.laboratorio.model.Pedido;
import com.espe.laboratorio.service.PedidoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<Pedido> porEstado(@RequestParam String estado) {
        return pedidoService.obtenerPorEstado(estado);
    }
}
```

### `PedidoControllerTest.java` (Prueba Unitaria)
Prueba que aísla la capa web utilizando Mockito para simular el comportamiento del `PedidoService`.

```java
package com.espe.laboratorio.controller;

import com.espe.laboratorio.model.Pedido;
import com.espe.laboratorio.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    void should_return_pedidos_pendientes() throws Exception {
        // Arrange: Simulamos que el servicio devolverá una lista con 1 pedido de Ana
        given(pedidoService.obtenerPorEstado("PENDIENTE"))
                .willReturn(List.of(new Pedido(1L, "Ana", 25.0, "PENDIENTE")));

        // Act & Assert: Realizamos petición GET y validamos JSON
        mockMvc.perform(get("/api/pedidos").param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cliente").value("Ana"));
    }
}
```
