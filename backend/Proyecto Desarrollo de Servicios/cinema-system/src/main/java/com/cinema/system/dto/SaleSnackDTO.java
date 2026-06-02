package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SaleSnackDTO {
    private Integer snackOrderId;
    private BigDecimal total;
    private List<SnackOrderItemResponseDTO> items;
}