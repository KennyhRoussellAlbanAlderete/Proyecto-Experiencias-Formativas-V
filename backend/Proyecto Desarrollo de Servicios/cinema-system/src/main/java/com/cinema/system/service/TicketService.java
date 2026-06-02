package com.cinema.system.service;

import com.cinema.system.dto.TicketRequestDTO;
import com.cinema.system.dto.TicketResponseDTO;
import com.cinema.system.entity.Sale;
import com.cinema.system.entity.SaleTicket;
import com.cinema.system.entity.Showing;
import com.cinema.system.entity.Ticket;
import com.cinema.system.entity.Ticket.TicketStatus;
import com.cinema.system.entity.User;
import com.cinema.system.repository.SaleRepository;
import com.cinema.system.repository.SaleTicketRepository;
import com.cinema.system.repository.ShowingRepository;
import com.cinema.system.repository.TicketRepository;
import com.cinema.system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ShowingRepository showingRepository;
    
    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleTicketRepository saleTicketRepository;

    @Autowired
    private UserRepository userRepository;

    // GET - Obtener todos los boletos
    public List<TicketResponseDTO> getAllTickets() {
        return ticketRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener boleto por ID
    public TicketResponseDTO getTicketById(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));
        return mapToDTO(ticket);
    }

    // GET - Obtener boletos por usuario
    public List<TicketResponseDTO> getTicketsByUser(Integer userId) {
        return ticketRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
 // GET - Obtener boletos por funcion
    public List<TicketResponseDTO> getTicketsByShowing(Integer showingId) {
        return ticketRepository.findByShowingId(showingId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

 // POST - Comprar boleto
    public TicketResponseDTO purchaseTicket(TicketRequestDTO request) {

        Showing showing = showingRepository.findById(request.getShowingId())
                .orElseThrow(() -> new RuntimeException("Funcion no encontrada"));

        if (showing.getAvailableSeats() <= 0) {
            throw new RuntimeException("No hay asientos disponibles");
        }

        if (ticketRepository.existsByShowingIdAndSeat(
                request.getShowingId(), request.getSeat())) {
            throw new RuntimeException("El asiento ya esta ocupado");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Ticket ticket = new Ticket();
        ticket.setShowing(showing);
        ticket.setUser(user);
        ticket.setSeat(request.getSeat());
        ticket.setPrice(showing.getPrice());
        ticket.setStatus(TicketStatus.ACTIVE);

        // Reducir asientos disponibles
        showing.setAvailableSeats(showing.getAvailableSeats() - 1);
        showingRepository.save(showing);

        Ticket saved = ticketRepository.save(ticket);

        return mapToDTO(saved);
    }

    // PUT - Cancelar boleto
    public TicketResponseDTO cancelTicket(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new RuntimeException("El boleto ya esta cancelado");
        }

        ticket.setStatus(TicketStatus.CANCELLED);

        // Devolver asiento disponible
        Showing showing = ticket.getShowing();
        showing.setAvailableSeats(showing.getAvailableSeats() + 1);
        showingRepository.save(showing);

        Ticket updated = ticketRepository.save(ticket);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar boleto
    public void deleteTicket(Integer id) {
        if (!ticketRepository.existsById(id)) {
            throw new RuntimeException("Boleto no encontrado");
        }
        ticketRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    private TicketResponseDTO mapToDTO(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO();
        dto.setId(ticket.getId());
        dto.setMovieTitle(ticket.getShowing().getMovie().getTitle());
        dto.setRoom(ticket.getShowing().getRoom());
        dto.setShowDate(ticket.getShowing().getShowDate().toString());
        dto.setShowTime(ticket.getShowing().getShowTime().toString());
        dto.setSeat(ticket.getSeat());
        dto.setPrice(ticket.getPrice());
        dto.setStatus(ticket.getStatus().name());
        dto.setUsername(ticket.getUser().getUsername());
        dto.setPurchasedAt(ticket.getPurchasedAt());
        return dto;
    }
}