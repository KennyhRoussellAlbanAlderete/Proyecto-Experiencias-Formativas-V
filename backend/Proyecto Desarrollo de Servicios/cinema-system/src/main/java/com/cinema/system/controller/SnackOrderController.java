package com.cinema.system.controller;

import com.cinema.system.dto.SnackOrderRequestDTO;
import com.cinema.system.dto.SnackOrderResponseDTO;
import com.cinema.system.service.SnackOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/snack-orders")
@CrossOrigin(origins = "*")
public class SnackOrderController {

    @Autowired
    private SnackOrderService snackOrderService;

    // GET - Obtener todas las ordenes
    @GetMapping
    public ResponseEntity<List<SnackOrderResponseDTO>> getAllOrders() {
        return ResponseEntity.ok(snackOrderService.getAllOrders());
    }

    // GET - Obtener orden por ID
    @GetMapping("/{id}")
    public ResponseEntity<SnackOrderResponseDTO> getOrderById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(snackOrderService.getOrderById(id));
    }

    // GET - Obtener ordenes por usuario
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SnackOrderResponseDTO>> getOrdersByUser(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(snackOrderService.getOrdersByUser(userId));
    }

    // POST - Crear orden
    @PostMapping
    public ResponseEntity<SnackOrderResponseDTO> createOrder(
            @RequestBody SnackOrderRequestDTO request) {
        return ResponseEntity.ok(snackOrderService.createOrder(request));
    }

    // PUT - Cancelar orden
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SnackOrderResponseDTO> cancelOrder(
            @PathVariable Integer id) {
        return ResponseEntity.ok(snackOrderService.cancelOrder(id));
    }

    // DELETE - Eliminar orden
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(@PathVariable Integer id) {
        snackOrderService.deleteOrder(id);
        return ResponseEntity.ok("Orden eliminada correctamente");
    }
}