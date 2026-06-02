package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaleTicketDTO {
    private Integer ticketId;
    private String movieTitle;
    private String room;
    private String showDate;
    private String showTime;
    private String seat;
    private BigDecimal price;
}