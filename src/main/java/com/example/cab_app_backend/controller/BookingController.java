package com.example.cab_app_backend.controller;

import com.example.cab_app_backend.dto.BookingRequest;
import com.example.cab_app_backend.model.Booking;
import com.example.cab_app_backend.service.BookingService;
import com.example.cab_app_backend.dto.BookingAcceptRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/create")
    public ResponseEntity<Booking> createBooking(
            Authentication authentication,
            @Valid @RequestBody BookingRequest request
    ) {
        Booking booking = bookingService.createBooking(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getMyBookings(authentication.getName()));
    }

    @PutMapping("/driver/accept/{bookingId}")
    public ResponseEntity<Booking> acceptBooking(
            Authentication authentication,
            @PathVariable String bookingId,
            @Valid @RequestBody BookingAcceptRequest request
    ) {
        return ResponseEntity.ok(
                bookingService.acceptBooking(authentication.getName(), bookingId, request)
        );
    }

    @GetMapping("/driver/my")
    public ResponseEntity<List<Booking>> getBookingsForLoggedDriver(Authentication authentication) {
        return ResponseEntity.ok(
                bookingService.getBookingsForLoggedDriver(authentication.getName())
        );
    }

    @GetMapping("/driver/{bookingId}")
    public ResponseEntity<Booking> getBookingByIdForDriver(
            Authentication authentication,
            @PathVariable String bookingId
    ) {
        return ResponseEntity.ok(
                bookingService.getBookingByIdForDriver(authentication.getName(), bookingId)
        );
    }
}