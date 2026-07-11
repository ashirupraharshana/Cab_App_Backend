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

    // This carId is actually selected vehicleId
    @Field("car_id")
    private String carId;

    private String location;

    @Field("total_distance")
    private double totalDistance;

    @Field("total_price")
    private double totalPrice;

    @Field("created_at")
    private LocalDateTime createdAt;

    // 0 = Pending, 1 = Accepted
    private int status;
}