package com.cinema.system.controller;

import com.cinema.system.dto.AccessRequestDTO;
import com.cinema.system.dto.AccessResponseDTO;
import com.cinema.system.service.AccessLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/access")
@CrossOrigin(origins = "*")
public class AccessLogController {

    @Autowired
    private AccessLogService accessLogService;

    // GET - Obtener todos los registros
    @GetMapping
    public ResponseEntity<List<AccessResponseDTO>> getAllAccessLogs() {
        return ResponseEntity.ok(accessLogService.getAllAccessLogs());
    }

    // GET - Obtener registro por ID
    @GetMapping("/{id}")
    public ResponseEntity<AccessResponseDTO> getAccessLogById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(accessLogService.getAccessLogById(id));
    }

    // GET - Obtener accesos por boleto
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<AccessResponseDTO>> getAccessLogsByTicket(
            @PathVariable Integer ticketId) {
        return ResponseEntity.ok(
                accessLogService.getAccessLogsByTicket(ticketId));
    }

    // POST - Validar acceso
    @PostMapping("/validate")
    public ResponseEntity<AccessResponseDTO> validateAccess(
            @RequestBody AccessRequestDTO request) {
        return ResponseEntity.ok(accessLogService.validateAccess(request));
    }

    // PUT - Actualizar registro
    @PutMapping("/{id}")
    public ResponseEntity<AccessResponseDTO> updateAccessLog(
            @PathVariable Integer id,
            @RequestBody AccessRequestDTO request) {
        return ResponseEntity.ok(
                accessLogService.updateAccessLog(id, request));
    }

    // DELETE - Eliminar registro
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccessLog(@PathVariable Integer id) {
        accessLogService.deleteAccessLog(id);
        return ResponseEntity.ok("Registro eliminado correctamente");
    }
}