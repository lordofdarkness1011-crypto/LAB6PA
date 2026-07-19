package com.espe.laboratorio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void should_return_bad_request_when_precio_is_negative() throws Exception {
        // Arrange
        String jsonPayload = """
                {
                    "nombre": "Laptop",
                    "precio": -50.0
                }
                """;

        // Act & Assert: Debe devolver HTTP 400 (Bad Request)
        mockMvc.perform(post("/api/productos/validar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isBadRequest());
    }
}
