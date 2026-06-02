package com.cinema.system.service;

import com.cinema.system.dto.*;
import com.cinema.system.entity.*;
import com.cinema.system.entity.Sale.SaleStatus;
import com.cinema.system.entity.Sale.SaleType;
import com.cinema.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleTicketRepository saleTicketRepository;

    @Autowired
    private SaleSnackRepository saleSnackRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private SnackOrderRepository snackOrderRepository;

    // GET - Obtener todas las ventas
    public List<SaleResponseDTO> getAllSales() {
        return saleRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener venta por ID
    public SaleResponseDTO getSaleById(Integer id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Venta no encontrada"));
        return mapToDTO(sale);
    }

    // GET - Obtener ventas por usuario
    public List<SaleResponseDTO> getSalesByUser(Integer userId) {
        return saleRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

 // POST - Crear venta
    public SaleResponseDTO createSale(SaleRequestDTO request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException(
                        "Usuario no encontrado"));

        User cashier = userRepository.findById(request.getCashierId())
                .orElseThrow(() -> new RuntimeException(
                        "Cajero no encontrado"));

        Sale sale = new Sale();
        sale.setUser(user);
        sale.setCashier(cashier);
        sale.setStatus(Sale.SaleStatus.COMPLETED);
        sale.setTotal(BigDecimal.ZERO);

        boolean hasTickets = request.getTicketIds() != null
                && !request.getTicketIds().isEmpty();
        boolean hasSnacks = request.getSnackOrderId() != null;

        if (hasTickets && hasSnacks) {
            sale.setSaleType(Sale.SaleType.MIXED);
        } else if (hasTickets) {
            sale.setSaleType(Sale.SaleType.TICKET);
        } else {
            sale.setSaleType(Sale.SaleType.SNACK);
        }

        Sale savedSale = saleRepository.save(sale);
        BigDecimal total = BigDecimal.ZERO;

        if (hasTickets) {
            for (Integer ticketId : request.getTicketIds()) {
                Ticket ticket = ticketRepository.findById(ticketId)
                        .orElseThrow(() -> new RuntimeException(
                                "Boleto no encontrado"));
                SaleTicket saleTicket = new SaleTicket();
                saleTicket.setSale(savedSale);
                saleTicket.setTicket(ticket);
                saleTicket.setPrice(ticket.getPrice());
                saleTicketRepository.save(saleTicket);
                total = total.add(ticket.getPrice());
            }
        }

        if (hasSnacks) {
            SnackOrder snackOrder = snackOrderRepository
                    .findById(request.getSnackOrderId())
                    .orElseThrow(() -> new RuntimeException(
                            "Orden no encontrada"));
            SaleSnack saleSnack = new SaleSnack();
            saleSnack.setSale(savedSale);
            saleSnack.setSnackOrder(snackOrder);
            saleSnack.setTotal(snackOrder.getTotal());
            saleSnackRepository.save(saleSnack);
            total = total.add(snackOrder.getTotal());
        }

        savedSale.setTotal(total);
        saleRepository.save(savedSale);

        return mapToDTO(saleRepository.findById(
                savedSale.getId()).orElseThrow());
    }
    
    // PUT - Cancelar venta
    public SaleResponseDTO cancelSale(Integer id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Venta no encontrada"));
        sale.setStatus(SaleStatus.CANCELLED);
        return mapToDTO(saleRepository.save(sale));
    }

    // DELETE - Eliminar venta
    public void deleteSale(Integer id) {
        if (!saleRepository.existsById(id)) {
            throw new RuntimeException("Venta no encontrada");
        }
        saleRepository.deleteById(id);
    }

    // ===== REPORTES =====
    public BigDecimal getTotalRevenue() {
        BigDecimal total = saleRepository.getTotalRevenue();
        return total != null ? total : BigDecimal.ZERO;
    }

    public Long getTotalSales() {
        return saleRepository.getTotalSales();
    }

    // Convertir Entity a DTO
    private SaleResponseDTO mapToDTO(Sale sale) {
        SaleResponseDTO dto = new SaleResponseDTO();
        dto.setId(sale.getId());
        dto.setUsername(sale.getUser().getUsername());
        dto.setCashierName(sale.getCashier().getUsername());
        dto.setSaleType(sale.getSaleType().name());
        dto.setTotal(sale.getTotal());
        dto.setStatus(sale.getStatus().name());
        dto.setCreatedAt(sale.getCreatedAt());

        if (sale.getTickets() != null) {
            dto.setTickets(sale.getTickets().stream()
                    .map(this::mapTicketToDTO)
                    .collect(Collectors.toList()));
        }

        if (sale.getSnacks() != null) {
            dto.setSnacks(sale.getSnacks().stream()
                    .map(this::mapSnackToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private SaleTicketDTO mapTicketToDTO(SaleTicket st) {
        SaleTicketDTO dto = new SaleTicketDTO();
        dto.setTicketId(st.getTicket().getId());
        dto.setMovieTitle(st.getTicket().getShowing()
                .getMovie().getTitle());
        dto.setRoom(st.getTicket().getShowing().getRoom());
        dto.setShowDate(st.getTicket().getShowing()
                .getShowDate().toString());
        dto.setShowTime(st.getTicket().getShowing()
                .getShowTime().toString());
        dto.setSeat(st.getTicket().getSeat());
        dto.setPrice(st.getPrice());
        return dto;
    }

    private SaleSnackDTO mapSnackToDTO(SaleSnack ss) {
        SaleSnackDTO dto = new SaleSnackDTO();
        dto.setSnackOrderId(ss.getSnackOrder().getId());
        dto.setTotal(ss.getSnackOrder().getTotal());

        if (ss.getSnackOrder().getItems() != null) {
            List<SnackOrderItemResponseDTO> items = ss.getSnackOrder()
                    .getItems().stream()
                    .map(item -> {
                        SnackOrderItemResponseDTO itemDto =
                            new SnackOrderItemResponseDTO();
                        itemDto.setId(item.getId());
                        itemDto.setProductName(
                            item.getProduct().getName());
                        itemDto.setQuantity(item.getQuantity());
                        itemDto.setUnitPrice(item.getUnitPrice());
                        itemDto.setSubtotal(item.getSubtotal());
                        return itemDto;
                    })
                    .collect(Collectors.toList());
            dto.setItems(items);
        }
        return dto;
    }
}