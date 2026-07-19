package com.espe.laboratorio.controller;

import com.espe.laboratorio.model.Producto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @PostMapping("/validar")
    public ResponseEntity<String> validarProducto(@Valid @RequestBody Producto producto) {
        return ResponseEntity.ok("Producto válido");
    }
}
