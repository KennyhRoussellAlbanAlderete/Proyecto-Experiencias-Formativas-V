package com.cinema.system.controller;

import com.cinema.system.dto.SnackProductDTO;
import com.cinema.system.service.SnackProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/snacks")
@CrossOrigin(origins = "*")
public class SnackProductController {

    @Autowired
    private SnackProductService snackProductService;

    // GET - Obtener todos los productos
    @GetMapping
    public ResponseEntity<List<SnackProductDTO>> getAllProducts() {
        return ResponseEntity.ok(snackProductService.getAllProducts());
    }

    // GET - Obtener producto por ID
    @GetMapping("/{id}")
    public ResponseEntity<SnackProductDTO> getProductById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(snackProductService.getProductById(id));
    }

    // GET - Obtener productos activos
    @GetMapping("/active")
    public ResponseEntity<List<SnackProductDTO>> getActiveProducts() {
        return ResponseEntity.ok(snackProductService.getActiveProducts());
    }

    // GET - Obtener productos por categoria
    @GetMapping("/category/{category}")
    public ResponseEntity<List<SnackProductDTO>> getProductsByCategory(
            @PathVariable String category) {
        return ResponseEntity.ok(
                snackProductService.getProductsByCategory(category));
    }

    // POST - Crear producto
    @PostMapping
    public ResponseEntity<SnackProductDTO> createProduct(
            @RequestBody SnackProductDTO dto) {
        return ResponseEntity.ok(snackProductService.createProduct(dto));
    }

    // PUT - Actualizar producto
    @PutMapping("/{id}")
    public ResponseEntity<SnackProductDTO> updateProduct(
            @PathVariable Integer id,
            @RequestBody SnackProductDTO dto) {
        return ResponseEntity.ok(snackProductService.updateProduct(id, dto));
    }

    // DELETE - Eliminar producto
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Integer id) {
        snackProductService.deleteProduct(id);
        return ResponseEntity.ok("Producto eliminado correctamente");
    }
}