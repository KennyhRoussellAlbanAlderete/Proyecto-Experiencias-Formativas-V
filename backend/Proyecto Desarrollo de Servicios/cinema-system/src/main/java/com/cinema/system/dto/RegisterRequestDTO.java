package com.cinema.system.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    
    private String username;
    private String password;
    private String email;
    private String role;
}