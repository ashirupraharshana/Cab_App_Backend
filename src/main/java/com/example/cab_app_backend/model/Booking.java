package com.example.cab_app_backend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "bookings")
@Data
public class Booking {

    @Id
    private String bookingId;

    @Field("user_id")
    private String userId;

    // This carId means selected vehicleId
    @Field("car_id")
    private String carId;

    @Field("pickup_location")
    private String pickupLocation;

    @Field("drop_location")
    private String dropLocation;

    @Field("total_distance")
    private double totalDistance;

    @Field("total_price")
    private double totalPrice;

    @Field("pickup_latitude")
    private double pickupLatitude;

    @Field("pickup_longitude")
    private double pickupLongitude;

    @Field("drop_latitude")
    private double dropLatitude;

    @Field("drop_longitude")
    private double dropLongitude;

    @Field("driver_latitude")
    private double driverLatitude;

    @Field("driver_longitude")
    private double driverLongitude;

    @Field("driver_location")
    private String driverLocation;

    @Field("driver_to_pickup_distance")
    private double driverToPickupDistance;

    @Field("extra_pickup_distance")
    private double extraPickupDistance;

    @Field("extra_pickup_charge")
    private double extraPickupCharge;

    @Field("final_total_price")
    private double finalTotalPrice;

    @Field("created_at")
    private LocalDateTime createdAt;

    // 0 = Pending, 1 = Accepted
    private int status;
}