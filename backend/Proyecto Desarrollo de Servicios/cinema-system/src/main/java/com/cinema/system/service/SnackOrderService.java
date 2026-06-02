package com.cinema.system.service;

import com.cinema.system.dto.SnackOrderItemRequestDTO;
import com.cinema.system.dto.SnackOrderItemResponseDTO;
import com.cinema.system.dto.SnackOrderRequestDTO;
import com.cinema.system.dto.SnackOrderResponseDTO;
import com.cinema.system.entity.*;
import com.cinema.system.entity.SnackOrder.OrderStatus;
import com.cinema.system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SnackOrderService {

    @Autowired
    private SnackOrderRepository snackOrderRepository;

    @Autowired
    private SnackOrderItemRepository snackOrderItemRepository;

    @Autowired
    private SnackProductRepository snackProductRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleSnackRepository saleSnackRepository;

    // GET - Obtener todas las ordenes
    public List<SnackOrderResponseDTO> getAllOrders() {
        return snackOrderRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // GET - Obtener orden por ID
    public SnackOrderResponseDTO getOrderById(Integer id) {
        SnackOrder order = snackOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
        return mapToDTO(order);
    }

    // GET - Obtener ordenes por usuario
    public List<SnackOrderResponseDTO> getOrdersByUser(Integer userId) {
        return snackOrderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // POST - Crear orden
    public SnackOrderResponseDTO createOrder(SnackOrderRequestDTO request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Primero calculamos total y validamos stock
        List<SnackOrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        SnackOrder order = new SnackOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setTotal(BigDecimal.ZERO);
        SnackOrder savedOrder = snackOrderRepository.save(order);

        for (SnackOrderItemRequestDTO itemRequest : request.getItems()) {

            SnackProduct product = snackProductRepository
                    .findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Producto no encontrado"));

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para: "
                        + product.getName());
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            SnackOrderItem item = new SnackOrderItem();
            item.setOrder(savedOrder);
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setSubtotal(subtotal);
            snackOrderItemRepository.save(item);
            items.add(item);
            total = total.add(subtotal);

            // Reducir stock
            product.setStock(product.getStock() - itemRequest.getQuantity());
            snackProductRepository.save(product);
        }

        savedOrder.setTotal(total);
        savedOrder.setStatus(OrderStatus.COMPLETED);
        savedOrder.setItems(items);
        snackOrderRepository.save(savedOrder);
    
        // Recargamos desde BD para obtener items correctamente
        return mapToDTO(snackOrderRepository.findById(savedOrder.getId())
                .orElseThrow(() -> new RuntimeException("Error al recuperar orden")));
    }

    // PUT - Cancelar orden
    public SnackOrderResponseDTO cancelOrder(Integer id) {
        SnackOrder order = snackOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("La orden ya esta cancelada");
        }

        // Devolver stock
        for (SnackOrderItem item : order.getItems()) {
            SnackProduct product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            snackProductRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        SnackOrder updated = snackOrderRepository.save(order);
        return mapToDTO(updated);
    }

    // DELETE - Eliminar orden
    public void deleteOrder(Integer id) {
        if (!snackOrderRepository.existsById(id)) {
            throw new RuntimeException("Orden no encontrada");
        }
        snackOrderRepository.deleteById(id);
    }

    // Convertir Entity a DTO
    private SnackOrderResponseDTO mapToDTO(SnackOrder order) {
        SnackOrderResponseDTO dto = new SnackOrderResponseDTO();
        dto.setId(order.getId());
        dto.setUsername(order.getUser().getUsername());
        dto.setTotal(order.getTotal());
        dto.setStatus(order.getStatus().name());
        dto.setCreatedAt(order.getCreatedAt());

        if (order.getItems() != null) {
            List<SnackOrderItemResponseDTO> itemDTOs = order.getItems()
                    .stream()
                    .map(this::mapItemToDTO)
                    .collect(Collectors.toList());
            dto.setItems(itemDTOs);
        }

        return dto;
    }

    private SnackOrderItemResponseDTO mapItemToDTO(SnackOrderItem item) {
        SnackOrderItemResponseDTO dto = new SnackOrderItemResponseDTO();
        dto.setId(item.getId());
        dto.setProductName(item.getProduct().getName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }
}