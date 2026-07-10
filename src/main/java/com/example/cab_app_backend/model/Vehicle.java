package com.example.cab_app_backend.model;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "vehicles")
@Data
public class Vehicle {

    @Id
    private String vehicleId;

    @Indexed
    @Field("driver_id")
    private String driverId;

    @Indexed(unique = true)
    @Field("registration_number")
    private String registrationNumber;

    private String brand;
    private String model;

    @Field("manufacture_year")
    private int manufactureYear;

    private String color;

    @Field("vehicle_type")
    private String vehicleType;

    @Field("fuel_type")
    private String fuelType;

    private String transmission;

    @Field("passenger_capacity")
    private int passengerCapacity;

    @Field("service_category")
    private String serviceCategory;

    @Field("price_per_km")
    private double pricePerKm;

    @Field("has_ac")
    private boolean hasAc;

    @Field("has_wifi")
    private boolean hasWifi;

    @Field("has_usb")
    private boolean hasUsb;

    @Field("has_baby_seat")
    private boolean hasBabySeat;

    @Field("has_wheelchair_access")
    private boolean hasWheelchairAccess;

    @Field("has_luggage_space")
    private boolean hasLuggageSpace;

    @Field("front_image")
    private String frontImage;

    @Field("back_image")
    private String backImage;

    @Field("left_image")
    private String leftImage;

    @Field("right_image")
    private String rightImage;

    @Field("interior_image")
    private String interiorImage;

    private int status;

    private int availability;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Version
    private Long version;
}