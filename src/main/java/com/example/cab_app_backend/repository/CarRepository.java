package com.example.cab_app_backend.repository;

import com.example.cab_app_backend.model.Car;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends MongoRepository<Car, String> {

    List<Car> findByStatus(int status);

    boolean existsByLicensePlateIgnoreCase(String licensePlate);

    Optional<Car> findByLicensePlateIgnoreCase(String licensePlate);
}