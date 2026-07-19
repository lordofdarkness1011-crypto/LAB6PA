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
