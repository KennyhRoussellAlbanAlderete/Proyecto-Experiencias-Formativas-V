package com.cinema.system.dto;

import lombok.Data;

@Data
public class UserDTO {
    
    private Integer id;
    private String username;
    private String email;
    private String role;
    private Boolean enabled;
}