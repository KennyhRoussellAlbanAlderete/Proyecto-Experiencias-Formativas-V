package com.cinema.system.dto;

import lombok.Data;

@Data
public class AccessRequestDTO {

    private Integer ticketId;
    private Integer validatedBy;
}