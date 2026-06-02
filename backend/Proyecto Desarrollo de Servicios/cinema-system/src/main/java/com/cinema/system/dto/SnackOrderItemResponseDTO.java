package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SnackOrderItemResponseDTO {

    private Integer id;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}