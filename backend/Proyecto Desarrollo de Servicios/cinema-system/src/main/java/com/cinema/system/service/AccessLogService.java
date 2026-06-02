package com.cinema.system.service;

import com.cinema.system.dto.AccessRequestDTO;
import com.cinema.system.dto.AccessResponseDTO;
import com.cinema.system.entity.AccessLog;
import com.cinema.system.entity.AccessLog.AccessStatus;
import com.cinema.system.entity.Ticket;
import com.cinema.system.entity.Ticket.TicketStatus;
import com.cinema.system.entity.User;
import com.cinema.system.repository.AccessLogRepository;
import com.cinema.system.repository.TicketRepository;
import com.cinema.system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccessLogService {

    @Autowired
    private AccessLogRepository accessLogRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    // GET - Obtener todos los accesos
    public List<AccessResponseDTO> getAllAccessLogs() {
        return accessLogRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener acceso por ID
    public AccessResponseDTO getAccessLogById(Integer id) {
        AccessLog log = accessLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado"));
        return mapToDTO(log);
    }

    // GET - Obtener accesos por boleto
    public List<AccessResponseDTO> getAccessLogsByTicket(Integer ticketId) {
        return accessLogRepository.findByTicketId(ticketId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // POST - Validar acceso
    public AccessResponseDTO validateAccess(AccessRequestDTO request) {

        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        User validator = userRepository.findById(request.getValidatedBy())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        AccessLog log = new AccessLog();
        log.setTicket(ticket);
        log.setValidatedBy(validator);

        // Validar si el boleto esta activo
        if (ticket.getStatus() == TicketStatus.ACTIVE) {
            log.setStatus(AccessStatus.GRANTED);
            log.setDenialReason(null);

            // Marcar boleto como usado
            ticket.setStatus(TicketStatus.CANCELLED);
            ticketRepository.save(ticket);

        } else {
            log.setStatus(AccessStatus.DENIED);
            log.setDenialReason("Boleto cancelado o ya utilizado");
        }

        AccessLog saved = accessLogRepository.save(log);
        return mapToDTO(saved);
    }

    // PUT - Actualizar registro de acceso
    public AccessResponseDTO updateAccessLog(Integer id,
            AccessRequestDTO request) {
        AccessLog log = accessLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado"));

        User validator = userRepository.findById(request.getValidatedBy())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        log.setValidatedBy(validator);
        AccessLog updated = accessLogRepository.save(log);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar registro de acceso
    public void deleteAccessLog(Integer id) {
        if (!accessLogRepository.existsById(id)) {
            throw new RuntimeException("Registro no encontrado");
        }
        accessLogRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    private AccessResponseDTO mapToDTO(AccessLog log) {
        AccessResponseDTO dto = new AccessResponseDTO();
        dto.setId(log.getId());
        dto.setTicketId(log.getTicket().getId());
        dto.setMovieTitle(log.getTicket().getShowing().getMovie().getTitle());
        dto.setRoom(log.getTicket().getShowing().getRoom());
        dto.setSeat(log.getTicket().getSeat());
        dto.setUsername(log.getTicket().getUser().getUsername());
        dto.setValidatedBy(log.getValidatedBy().getUsername());
        dto.setValidatedAt(log.getValidatedAt());
        dto.setStatus(log.getStatus().name());
        dto.setDenialReason(log.getDenialReason());
        return dto;
    }
}