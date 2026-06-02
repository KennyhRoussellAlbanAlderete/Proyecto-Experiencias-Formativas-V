package com.cinema.system.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ShowingDTO {

    private Integer id;
    private String movieTitle;
    private String room;
    private LocalDate showDate;
    private LocalTime showTime;
    private Integer capacity;
    private Integer availableSeats;
    private BigDecimal price;
    private String status;
}