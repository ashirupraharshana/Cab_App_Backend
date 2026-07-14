package com.example.cab_app_backend.service;

import com.example.cab_app_backend.dto.VehicleRequest;
import com.example.cab_app_backend.constants.VehicleStatus;
import com.example.cab_app_backend.constants.VehicleAvailability;
import com.example.cab_app_backend.exception.DuplicateResourceException;
import com.example.cab_app_backend.exception.ResourceNotFoundException;
import com.example.cab_app_backend.exception.UserNotFoundException;
import com.example.cab_app_backend.model.User;
import com.example.cab_app_backend.model.Vehicle;
import com.example.cab_app_backend.repository.UserRepository;
import com.example.cab_app_backend.repository.VehicleRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleService(VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    public Vehicle addVehicle(String driverEmail, VehicleRequest request) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        if (driver.getUserrole() != 1) {
            throw new AccessDeniedException("Only drivers can add vehicles");
        }

        String registrationNumber = normalizeRegistrationNumber(request.getRegistrationNumber());

        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(registrationNumber)) {
            throw new DuplicateResourceException("Registration number already exists: " + registrationNumber);
        }

        Vehicle vehicle = new Vehicle();

        vehicle.setDriverId(driver.getId());
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setBrand(request.getBrand().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setManufactureYear(request.getManufactureYear());
        vehicle.setColor(request.getColor().trim());
        vehicle.setVehicleType(request.getVehicleType().trim());
        vehicle.setFuelType(request.getFuelType().trim());
        vehicle.setTransmission(request.getTransmission().trim());
        vehicle.setPassengerCapacity(request.getPassengerCapacity());
        vehicle.setServiceCategory(request.getServiceCategory().trim());
        vehicle.setPricePerKm(request.getPricePerKm());

        vehicle.setHasAc(request.isHasAc());
        vehicle.setHasWifi(request.isHasWifi());
        vehicle.setHasUsb(request.isHasUsb());
        vehicle.setHasBabySeat(request.isHasBabySeat());
        vehicle.setHasWheelchairAccess(request.isHasWheelchairAccess());
        vehicle.setHasLuggageSpace(request.isHasLuggageSpace());

        vehicle.setFrontImage(request.getFrontImage());
        vehicle.setBackImage(request.getBackImage());
        vehicle.setLeftImage(request.getLeftImage());
        vehicle.setRightImage(request.getRightImage());
        vehicle.setInteriorImage(request.getInteriorImage());

        vehicle.setStatus(VehicleStatus.PENDING);
        vehicle.setAvailability(VehicleAvailability.AVAILABLE);
        vehicle.setCreatedAt(LocalDateTime.now());

        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getMyVehicles(String driverEmail) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        return vehicleRepository.findByDriverId(driver.getId());
    }

    public Vehicle updateMyVehicle(String driverEmail, String vehicleId, VehicleRequest request) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!vehicle.getDriverId().equals(driver.getId())) {
            throw new AccessDeniedException("You can update only your own vehicle");
        }

        String registrationNumber = normalizeRegistrationNumber(request.getRegistrationNumber());

        Optional<Vehicle> sameNumberVehicle =
                vehicleRepository.findByRegistrationNumberIgnoreCase(registrationNumber);

        if (sameNumberVehicle.isPresent()
                && !sameNumberVehicle.get().getVehicleId().equals(vehicleId)) {
            throw new DuplicateResourceException("Registration number already exists: " + registrationNumber);
        }

        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setBrand(request.getBrand().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setManufactureYear(request.getManufactureYear());
        vehicle.setColor(request.getColor().trim());
        vehicle.setVehicleType(request.getVehicleType().trim());
        vehicle.setFuelType(request.getFuelType().trim());
        vehicle.setTransmission(request.getTransmission().trim());
        vehicle.setPassengerCapacity(request.getPassengerCapacity());
        vehicle.setServiceCategory(request.getServiceCategory().trim());
        vehicle.setPricePerKm(request.getPricePerKm());

        vehicle.setHasAc(request.isHasAc());
        vehicle.setHasWifi(request.isHasWifi());
        vehicle.setHasUsb(request.isHasUsb());
        vehicle.setHasBabySeat(request.isHasBabySeat());
        vehicle.setHasWheelchairAccess(request.isHasWheelchairAccess());
        vehicle.setHasLuggageSpace(request.isHasLuggageSpace());

        vehicle.setFrontImage(request.getFrontImage());
        vehicle.setBackImage(request.getBackImage());
        vehicle.setLeftImage(request.getLeftImage());
        vehicle.setRightImage(request.getRightImage());
        vehicle.setInteriorImage(request.getInteriorImage());

        vehicle.setStatus(VehicleStatus.PENDING);

        return vehicleRepository.save(vehicle);
    }

    public void deleteMyVehicle(String driverEmail, String vehicleId) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!vehicle.getDriverId().equals(driver.getId())) {
            throw new AccessDeniedException("You can delete only your own vehicle");
        }

        vehicleRepository.deleteById(vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> getPendingVehicles() {
        return vehicleRepository.findByStatus(VehicleStatus.PENDING);
    }

    public List<Vehicle> getApprovedAvailableVehicles() {
        return vehicleRepository.findByStatusAndAvailability(
                VehicleStatus.APPROVED,
                VehicleAvailability.AVAILABLE
        );
    }

    public Vehicle approveVehicle(String vehicleId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        vehicle.setStatus(VehicleStatus.APPROVED);

        return vehicleRepository.save(vehicle);
    }

    public Vehicle rejectVehicle(String vehicleId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        vehicle.setStatus(VehicleStatus.REJECTED);

        return vehicleRepository.save(vehicle);
    }

    public Vehicle updateAvailability(String vehicleId, int availability) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (availability < 0 || availability > 2) {
            throw new IllegalArgumentException("Availability must be 0, 1, or 2");
        }

        vehicle.setAvailability(availability);

        return vehicleRepository.save(vehicle);
    }
    private String normalizeRegistrationNumber(String registrationNumber) {
        return registrationNumber.trim().toUpperCase();
    }

    public Vehicle adminUpdateVehicle(String vehicleId, VehicleRequest request) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        String registrationNumber = normalizeRegistrationNumber(request.getRegistrationNumber());

        Optional<Vehicle> sameNumberVehicle =
                vehicleRepository.findByRegistrationNumberIgnoreCase(registrationNumber);

        if (sameNumberVehicle.isPresent()
                && !sameNumberVehicle.get().getVehicleId().equals(vehicleId)) {
            throw new DuplicateResourceException(
                    "Registration number already exists: " + registrationNumber
            );
        }

        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setBrand(request.getBrand().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setManufactureYear(request.getManufactureYear());
        vehicle.setColor(request.getColor().trim());
        vehicle.setVehicleType(request.getVehicleType().trim());
        vehicle.setFuelType(request.getFuelType().trim());
        vehicle.setTransmission(request.getTransmission().trim());
        vehicle.setPassengerCapacity(request.getPassengerCapacity());
        vehicle.setServiceCategory(request.getServiceCategory().trim());
        vehicle.setPricePerKm(request.getPricePerKm());

        vehicle.setHasAc(request.isHasAc());
        vehicle.setHasWifi(request.isHasWifi());
        vehicle.setHasUsb(request.isHasUsb());
        vehicle.setHasBabySeat(request.isHasBabySeat());
        vehicle.setHasWheelchairAccess(request.isHasWheelchairAccess());
        vehicle.setHasLuggageSpace(request.isHasLuggageSpace());

        vehicle.setFrontImage(request.getFrontImage());
        vehicle.setBackImage(request.getBackImage());
        vehicle.setLeftImage(request.getLeftImage());
        vehicle.setRightImage(request.getRightImage());
        vehicle.setInteriorImage(request.getInteriorImage());

        return vehicleRepository.save(vehicle);
    }

    public void adminDeleteVehicle(String vehicleId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        vehicleRepository.delete(vehicle);
    }

    public List<Vehicle> getAvailableApprovedVehicles() {
        return vehicleRepository.findByStatusAndAvailability(
                VehicleStatus.APPROVED,
                VehicleAvailability.AVAILABLE
        );
    }

    public Vehicle getVehicleById(String vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (vehicle.getStatus() != VehicleStatus.APPROVED ||
                vehicle.getAvailability() != VehicleAvailability.AVAILABLE) {
            throw new IllegalArgumentException("This vehicle is not available now");
        }

        return vehicle;
    }

    public Vehicle getMyVehicleById(String driverEmail, String vehicleId) {

        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new UserNotFoundException("Driver not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!vehicle.getDriverId().equals(driver.getId())) {
            throw new IllegalArgumentException("You can view only your own vehicle");
        }

        return vehicle;
    }
}