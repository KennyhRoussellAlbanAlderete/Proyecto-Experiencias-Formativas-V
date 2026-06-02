package com.cinema.system.dto;

import lombok.Data;

@Data
public class SnackOrderItemRequestDTO {

    private Integer productId;
    private Integer quantity;
}