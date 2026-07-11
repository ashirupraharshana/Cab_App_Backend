package com.example.cab_app_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BookingRequest {

    // This is selected vehicleId
    @NotBlank(message = "Car ID is required")
    private String carId;

    @NotBlank(message = "Location is required")
    private String location;

    @Positive(message = "Total distance must be greater than 0")
    private double totalDistance;
}