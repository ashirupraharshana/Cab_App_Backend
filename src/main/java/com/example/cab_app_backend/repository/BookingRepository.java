package com.example.cab_app_backend.repository;

import com.example.cab_app_backend.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findByUserId(String userId);

    List<Booking> findByCarId(String carId);

    List<Booking> findByStatus(int status);

    List<Booking> findByCarIdIn(List<String> carIds);

    boolean existsByUserIdAndCarIdAndStatusIn(String userId, String carId, List<Integer> statuses);
}