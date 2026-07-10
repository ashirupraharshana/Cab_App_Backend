package com.example.cab_app_backend.repository;

import com.example.cab_app_backend.model.Vehicle;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends MongoRepository<Vehicle, String> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);

    List<Vehicle> findByDriverId(String driverId);

    List<Vehicle> findByStatus(int status);

    List<Vehicle> findByStatusAndAvailability(int status, int availability);
}