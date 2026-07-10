package com.example.cab_app_backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VehicleRequest {

    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number cannot exceed 20 characters")
    private String registrationNumber;

    @NotBlank(message = "Brand is required")
    @Size(max = 50, message = "Brand cannot exceed 50 characters")
    private String brand;

    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model cannot exceed 50 characters")
    private String model;

    @Min(value = 1980, message = "Manufacture year must be valid")
    @Max(value = 2030, message = "Manufacture year must be valid")
    private int manufactureYear;

    @NotBlank(message = "Color is required")
    @Size(max = 30, message = "Color cannot exceed 30 characters")
    private String color;

    @NotBlank(message = "Vehicle type is required")
    @Size(max = 30, message = "Vehicle type cannot exceed 30 characters")
    private String vehicleType;

    @NotBlank(message = "Fuel type is required")
    @Size(max = 20, message = "Fuel type cannot exceed 20 characters")
    private String fuelType;

    @NotBlank(message = "Transmission is required")
    @Size(max = 20, message = "Transmission cannot exceed 20 characters")
    private String transmission;

    @Min(value = 1, message = "Passenger capacity must be at least 1")
    @Max(value = 60, message = "Passenger capacity cannot exceed 60")
    private int passengerCapacity;

    @NotBlank(message = "Service category is required")
    @Size(max = 30, message = "Service category cannot exceed 30 characters")
    private String serviceCategory;

    @NotNull(message = "Price per km is required")
    @Positive(message = "Price per km must be greater than 0")
    private Double pricePerKm;

    private boolean hasAc;
    private boolean hasWifi;
    private boolean hasUsb;
    private boolean hasBabySeat;
    private boolean hasWheelchairAccess;
    private boolean hasLuggageSpace;

    private String frontImage;
    private String backImage;
    private String leftImage;
    private String rightImage;
    private String interiorImage;
}