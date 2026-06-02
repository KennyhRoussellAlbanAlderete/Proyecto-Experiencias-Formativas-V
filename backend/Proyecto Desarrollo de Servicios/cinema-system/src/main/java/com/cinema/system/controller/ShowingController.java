package com.cinema.system.controller;

import com.cinema.system.dto.ShowingDTO;
import com.cinema.system.service.ShowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/showings")
@CrossOrigin(origins = "*")
public class ShowingController {

    @Autowired
    private ShowingService showingService;

    // GET - Obtener todas las funciones
    @GetMapping
    public ResponseEntity<List<ShowingDTO>> getAllShowings() {
        return ResponseEntity.ok(showingService.getAllShowings());
    }

    // GET - Obtener funcion por ID
    @GetMapping("/{id}")
    public ResponseEntity<ShowingDTO> getShowingById(@PathVariable Integer id) {
        return ResponseEntity.ok(showingService.getShowingById(id));
    }

    // POST - Crear funcion
    @PostMapping
    public ResponseEntity<ShowingDTO> createShowing(@RequestBody ShowingDTO dto) {
        return ResponseEntity.ok(showingService.createShowing(dto));
    }

    // PUT - Actualizar funcion
    @PutMapping("/{id}")
    public ResponseEntity<ShowingDTO> updateShowing(
            @PathVariable Integer id,
            @RequestBody ShowingDTO dto) {
        return ResponseEntity.ok(showingService.updateShowing(id, dto));
    }

    // DELETE - Eliminar funcion
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteShowing(@PathVariable Integer id) {
        showingService.deleteShowing(id);
        return ResponseEntity.ok("Funcion eliminada correctamente");
    }
}