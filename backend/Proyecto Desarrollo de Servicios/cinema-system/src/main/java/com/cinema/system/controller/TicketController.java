package com.cinema.system.controller;

import com.cinema.system.dto.TicketRequestDTO;
import com.cinema.system.dto.TicketResponseDTO;
import com.cinema.system.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    // GET - Obtener todos los boletos
    @GetMapping
    public ResponseEntity<List<TicketResponseDTO>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    // GET - Obtener boleto por ID
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponseDTO> getTicketById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    // GET - Obtener boletos por usuario
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TicketResponseDTO>> getTicketsByUser(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(ticketService.getTicketsByUser(userId));
    }
    
    // GET - Obtener boletos por funcion
    @GetMapping("/showing/{showingId}")
    public ResponseEntity<List<TicketResponseDTO>> getTicketsByShowing(
            @PathVariable Integer showingId) {
        return ResponseEntity.ok(
            ticketService.getTicketsByShowing(showingId));
    }

    // POST - Comprar boleto
    @PostMapping
    public ResponseEntity<TicketResponseDTO> purchaseTicket(
            @RequestBody TicketRequestDTO request) {
        return ResponseEntity.ok(ticketService.purchaseTicket(request));
    }

    // PUT - Cancelar boleto
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TicketResponseDTO> cancelTicket(
            @PathVariable Integer id) {
        return ResponseEntity.ok(ticketService.cancelTicket(id));
    }

    // DELETE - Eliminar boleto
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTicket(@PathVariable Integer id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.ok("Boleto eliminado correctamente");
    }
}