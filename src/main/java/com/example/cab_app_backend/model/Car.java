package com.example.cab_app_backend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "cars")
@Data
public class Car {

    @Id
    private String id;

    private String model;

    @Indexed(unique = true)
    private String licensePlate;

    private int seats;
    private int capacity;
    private int status; // 0 = Available, 1 = In Use, 2 = Maintenance
    private double pricePerKm;
    private String photo;

    @Version
    private Long version;
}