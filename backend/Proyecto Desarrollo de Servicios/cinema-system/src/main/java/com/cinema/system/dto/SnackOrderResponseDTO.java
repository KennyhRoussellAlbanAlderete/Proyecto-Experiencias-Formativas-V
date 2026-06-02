package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SnackOrderResponseDTO {

    private Integer id;
    private String username;
    private BigDecimal total;
    private String status;
    private LocalDateTime createdAt;
    private List<SnackOrderItemResponseDTO> items;
}