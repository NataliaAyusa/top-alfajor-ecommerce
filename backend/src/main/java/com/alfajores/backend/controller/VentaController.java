package com.alfajores.backend.controller;

import com.alfajores.backend.dto.CompraRequestDTO;
import com.alfajores.backend.model.Venta;
import com.alfajores.backend.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @GetMapping
    public List<Venta> listarVentas() {
        return ventaService.listarVentas();
    }

    @PostMapping("/confirmar")
    public ResponseEntity<?> confirmarCompra(@RequestBody CompraRequestDTO request) {
        try {
            if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
                return ResponseEntity.badRequest().body("El carrito está vacío.");
            }
            Venta ventaGuardada = ventaService.registrarVenta(request.getItems());
            return ResponseEntity.status(HttpStatus.CREATED).body(ventaGuardada);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}