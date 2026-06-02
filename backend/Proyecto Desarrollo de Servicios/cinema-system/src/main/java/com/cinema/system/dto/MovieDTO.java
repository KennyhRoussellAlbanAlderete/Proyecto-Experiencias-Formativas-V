package com.cinema.system.dto;

import lombok.Data;

@Data
public class MovieDTO {

    private Integer id;
    private String title;
    private String genre;
    private Integer duration;
    private String description;
    private String status;
    private String imageUrl;
}