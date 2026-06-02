package com.cinema.system.controller;

import com.cinema.system.dto.SaleRequestDTO;
import com.cinema.system.dto.SaleResponseDTO;
import com.cinema.system.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "*")
public class SaleController {

    @Autowired
    private SaleService saleService;

    // GET - Obtener todas las ventas
    @GetMapping
    public ResponseEntity<List<SaleResponseDTO>> getAllSales() {
        return ResponseEntity.ok(saleService.getAllSales());
    }

    // GET - Obtener venta por ID
    @GetMapping("/{id}")
    public ResponseEntity<SaleResponseDTO> getSaleById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(saleService.getSaleById(id));
    }

    // GET - Obtener ventas por usuario
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SaleResponseDTO>> getSalesByUser(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(saleService.getSalesByUser(userId));
    }

    // GET - Resumen para reportes
    @GetMapping("/reports/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", saleService.getTotalRevenue());
        summary.put("totalSales", saleService.getTotalSales());
        return ResponseEntity.ok(summary);
    }
    
    // GET - Obtener ventas por usuario
    @GetMapping("/client/{userId}")
    public ResponseEntity<List<SaleResponseDTO>> getSalesByClient(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(saleService.getSalesByUser(userId));
    }

    // POST - Crear venta
    @PostMapping
    public ResponseEntity<SaleResponseDTO> createSale(
            @RequestBody SaleRequestDTO request) {
        return ResponseEntity.ok(saleService.createSale(request));
    }

    // PUT - Cancelar venta
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SaleResponseDTO> cancelSale(
            @PathVariable Integer id) {
        return ResponseEntity.ok(saleService.cancelSale(id));
    }

    // DELETE - Eliminar venta
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSale(
            @PathVariable Integer id) {
        saleService.deleteSale(id);
        return ResponseEntity.ok("Venta eliminada correctamente");
    }
}