package com.cinema.system.dto;

import lombok.Data;
import java.util.List;

@Data
public class SnackOrderRequestDTO {

    private Integer userId;
    private List<SnackOrderItemRequestDTO> items;
}