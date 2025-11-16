package com.example.mts.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class MovieRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @NotBlank(message = "Genre is required")
    private String genre;
    
    @Size(max = 1000, message = "Description too long")
    private String description;
    
    @URL(message = "Invalid URL format")
    private String posterUrl;
    
    @URL(message = "Invalid URL format")
    private String trailerUrl;
}