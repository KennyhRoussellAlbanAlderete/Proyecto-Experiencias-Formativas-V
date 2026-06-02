package com.cinema.system.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AccessResponseDTO {

    private Integer id;
    private Integer ticketId;
    private String movieTitle;
    private String room;
    private String seat;
    private String username;
    private String validatedBy;
    private LocalDateTime validatedAt;
    private String status;
    private String denialReason;
}