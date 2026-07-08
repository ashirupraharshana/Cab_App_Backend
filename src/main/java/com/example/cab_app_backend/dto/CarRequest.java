package com.example.cab_app_backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CarRequest {

    @NotBlank(message = "Car model is required")
    @Size(min = 2, max = 50, message = "Car model must be between 2 and 50 characters")
    private String model;

    @NotBlank(message = "License plate is required")
    @Pattern(
            regexp = "^[A-Za-z0-9- ]{3,15}$",
            message = "License plate must contain only letters, numbers, spaces or hyphens"
    )
    private String licensePlate;

    @Min(value = 1, message = "Seats must be at least 1")
    @Max(value = 60, message = "Seats cannot be more than 60")
    private int seats;

    @Min(value = 100, message = "Engine capacity must be at least 100cc")
    @Max(value = 10000, message = "Engine capacity cannot be more than 10000cc")
    private int capacity;

    @Min(value = 0, message = "Status must be 0, 1 or 2")
    @Max(value = 2, message = "Status must be 0, 1 or 2")
    private int status;

    @Positive(message = "Price per km must be greater than 0")
    private double pricePerKm;

    private String photo;
}