package com.example.cab_app_backend.service;

import com.example.cab_app_backend.constants.BookingStatus;
import com.example.cab_app_backend.constants.VehicleAvailability;
import com.example.cab_app_backend.constants.VehicleStatus;
import com.example.cab_app_backend.dto.BookingRequest;
import com.example.cab_app_backend.dto.BookingAcceptRequest;
import com.example.cab_app_backend.exception.ResourceNotFoundException;
import com.example.cab_app_backend.exception.UserNotFoundException;
import com.example.cab_app_backend.model.Booking;
import com.example.cab_app_backend.model.User;
import com.example.cab_app_backend.model.Vehicle;
import com.example.cab_app_backend.repository.BookingRepository;
import com.example.cab_app_backend.repository.UserRepository;
import com.example.cab_app_backend.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            MongoTemplate mongoTemplate
    ) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Booking createBooking(String userEmail, BookingRequest request) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (request.getPickupLatitude() == null || request.getPickupLongitude() == null ||
                request.getDropLatitude() == null || request.getDropLongitude() == null) {
            throw new IllegalArgumentException("Pickup and drop coordinates are required");
        }

        if (request.getPickupLatitude() == 0 || request.getPickupLongitude() == 0 ||
                request.getDropLatitude() == 0 || request.getDropLongitude() == 0) {
            throw new IllegalArgumentException("Invalid pickup or drop coordinates");
        }

        List<Integer> activeStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.ACCEPTED
        );

        boolean alreadyBookedBySameCustomer =
                bookingRepository.existsByUserIdAndCarIdAndStatusIn(
                        user.getId(),
                        request.getCarId(),
                        activeStatuses
                );

        if (alreadyBookedBySameCustomer) {
            throw new IllegalArgumentException("You already have an active booking for this vehicle");
        }

        Query reserveQuery = new Query(
                Criteria.where("_id").is(request.getCarId())
                        .and("status").is(VehicleStatus.APPROVED)
                        .and("availability").is(VehicleAvailability.AVAILABLE)
        );

        Update reserveUpdate = new Update()
                .set("availability", VehicleAvailability.RESERVED);

        Vehicle vehicle = mongoTemplate.findAndModify(
                reserveQuery,
                reserveUpdate,
                FindAndModifyOptions.options().returnNew(true),
                Vehicle.class
        );

        if (vehicle == null) {
            throw new IllegalArgumentException("This vehicle is already booked or not available");
        }

        try {
            double totalPrice = vehicle.getPricePerKm() * request.getTotalDistance();
            totalPrice = Math.round(totalPrice * 100.0) / 100.0;

            Booking booking = new Booking();

            booking.setUserId(user.getId());
            booking.setCarId(vehicle.getVehicleId());

            booking.setPickupLocation(request.getPickupLocation().trim());
            booking.setDropLocation(request.getDropLocation().trim());

            booking.setPickupLatitude(request.getPickupLatitude());
            booking.setPickupLongitude(request.getPickupLongitude());
            booking.setDropLatitude(request.getDropLatitude());
            booking.setDropLongitude(request.getDropLongitude());

            booking.setTotalDistance(request.getTotalDistance());
            booking.setTotalPrice(totalPrice);
            booking.setFinalTotalPrice(totalPrice);
            booking.setCreatedAt(LocalDateTime.now());
            booking.setStatus(BookingStatus.PENDING);

            return bookingRepository.save(booking);

        } catch (RuntimeException ex) {
            Query rollbackQuery = new Query(
                    Criteria.where("_id").is(vehicle.getVehicleId())
                            .and("availability").is(VehicleAvailability.RESERVED)
            );

            Update rollbackUpdate = new Update()
                    .set("availability", VehicleAvailability.AVAILABLE);

            mongoTemplate.updateFirst(rollbackQuery, rollbackUpdate, Vehicle.class);

            throw ex;
        }
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getMyBookings(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return bookingRepository.findByUserId(user.getId());
    }

    public Booking acceptBooking(String driverEmail, String bookingId, BookingAcceptRequest request) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        if (driver.getUserrole() != 1) {
            throw new IllegalArgumentException("Only drivers can accept bookings");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Vehicle vehicle = vehicleRepository.findById(booking.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!vehicle.getDriverId().equals(driver.getId())) {
            throw new IllegalArgumentException("You can accept only your vehicle bookings");
        }

        if (booking.getStatus() == BookingStatus.ACCEPTED) {
            throw new IllegalArgumentException("Booking already accepted");
        }

        if (vehicle.getAvailability() != VehicleAvailability.RESERVED) {
            throw new IllegalArgumentException("This vehicle is not reserved for this booking");
        }

        booking.setDriverLocation(request.getDriverLocation());
        booking.setDriverLatitude(request.getDriverLatitude());
        booking.setDriverLongitude(request.getDriverLongitude());
        booking.setDriverToPickupDistance(request.getDriverToPickupDistance());
        booking.setExtraPickupDistance(request.getExtraPickupDistance());
        booking.setExtraPickupCharge(request.getExtraPickupCharge());
        booking.setFinalTotalPrice(request.getFinalTotalPrice());
        booking.setStatus(BookingStatus.ACCEPTED);

        vehicle.setAvailability(VehicleAvailability.BUSY);
        vehicleRepository.save(vehicle);

        return bookingRepository.save(booking);
    }
    public List<Booking> getBookingsForLoggedDriver(String driverEmail) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        if (driver.getUserrole() != 1) {
            throw new IllegalArgumentException("Only drivers can view driver bookings");
        }

        List<Vehicle> driverVehicles = vehicleRepository.findByDriverId(driver.getId());

        if (driverVehicles.isEmpty()) {
            return List.of();
        }

        List<String> vehicleIds = driverVehicles.stream()
                .map(Vehicle::getVehicleId)
                .toList();

        return bookingRepository.findByCarIdIn(vehicleIds);
    }

    public Booking getBookingByIdForDriver(String driverEmail, String bookingId) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        if (driver.getUserrole() != 1) {
            throw new IllegalArgumentException("Only drivers can view this booking");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Vehicle vehicle = vehicleRepository.findById(booking.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!vehicle.getDriverId().equals(driver.getId())) {
            throw new IllegalArgumentException("You can view only your vehicle bookings");
        }

        return booking;
    }


}