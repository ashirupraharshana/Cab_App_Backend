package com.example.cab_app_backend.service;

import com.example.cab_app_backend.constants.BookingStatus;
import com.example.cab_app_backend.constants.VehicleAvailability;
import com.example.cab_app_backend.constants.VehicleStatus;
import com.example.cab_app_backend.dto.BookingRequest;
import com.example.cab_app_backend.exception.ResourceNotFoundException;
import com.example.cab_app_backend.exception.UserNotFoundException;
import com.example.cab_app_backend.model.Booking;
import com.example.cab_app_backend.model.User;
import com.example.cab_app_backend.model.Vehicle;
import com.example.cab_app_backend.repository.BookingRepository;
import com.example.cab_app_backend.repository.UserRepository;
import com.example.cab_app_backend.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    public Booking createBooking(String userEmail, BookingRequest request) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (vehicle.getStatus() != VehicleStatus.APPROVED) {
            throw new IllegalArgumentException("This vehicle is not approved");
        }

        if (vehicle.getAvailability() != VehicleAvailability.AVAILABLE) {
            throw new IllegalArgumentException("This vehicle is not available");
        }

        double totalPrice = vehicle.getPricePerKm() * request.getTotalDistance();
        totalPrice = Math.round(totalPrice * 100.0) / 100.0;

        Booking booking = new Booking();

        booking.setUserId(user.getId());
        booking.setCarId(vehicle.getVehicleId());
        booking.setLocation(request.getLocation().trim());
        booking.setTotalDistance(request.getTotalDistance());
        booking.setTotalPrice(totalPrice);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getMyBookings(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return bookingRepository.findByUserId(user.getId());
    }

    public Booking acceptBooking(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Vehicle vehicle = vehicleRepository.findById(booking.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (booking.getStatus() == BookingStatus.ACCEPTED) {
            throw new IllegalArgumentException("Booking already accepted");
        }

        if (vehicle.getAvailability() != VehicleAvailability.AVAILABLE) {
            throw new IllegalArgumentException("Vehicle is not available now");
        }

        booking.setStatus(BookingStatus.ACCEPTED);

        vehicle.setAvailability(VehicleAvailability.BUSY);
        vehicleRepository.save(vehicle);

        return bookingRepository.save(booking);
    }
}