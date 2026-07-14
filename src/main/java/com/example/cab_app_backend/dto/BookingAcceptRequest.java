package com.example.cab_app_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class BookingAcceptRequest {

    @NotBlank(message = "Driver location is required")
    private String driverLocation;

    @NotNull(message = "Driver latitude is required")
    private Double driverLatitude;

    @NotNull(message = "Driver longitude is required")
    private Double driverLongitude;

    @PositiveOrZero(message = "Driver to pickup distance cannot be negative")
    private double driverToPickupDistance;

    @PositiveOrZero(message = "Extra pickup distance cannot be negative")
    private double extraPickupDistance;

    @PositiveOrZero(message = "Extra pickup charge cannot be negative")
    private double extraPickupCharge;

    @PositiveOrZero(message = "Final total price cannot be negative")
    private double finalTotalPrice;
}