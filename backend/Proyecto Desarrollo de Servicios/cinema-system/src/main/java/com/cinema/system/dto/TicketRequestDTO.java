package com.cinema.system.dto;

import lombok.Data;

@Data
public class TicketRequestDTO {

    private Integer showingId;
    private Integer userId;
    private String seat;
}