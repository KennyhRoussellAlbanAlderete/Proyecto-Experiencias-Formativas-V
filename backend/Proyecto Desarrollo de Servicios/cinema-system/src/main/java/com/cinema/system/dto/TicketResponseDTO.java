package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TicketResponseDTO {

    private Integer id;
    private String movieTitle;
    private String room;
    private String showDate;
    private String showTime;
    private String seat;
    private BigDecimal price;
    private String status;
    private String username;
    private LocalDateTime purchasedAt;
}