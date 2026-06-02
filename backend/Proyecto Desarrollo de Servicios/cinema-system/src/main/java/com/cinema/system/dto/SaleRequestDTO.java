package com.cinema.system.dto;

import lombok.Data;
import java.util.List;

@Data
public class SaleRequestDTO {
    private Integer userId;
    private Integer cashierId;
    private List<Integer> ticketIds;
    private Integer snackOrderId;
}