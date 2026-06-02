package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SnackProductDTO {

    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String category;
    private String status;
}