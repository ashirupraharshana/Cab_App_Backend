package com.example.cab_app_backend.service;

import com.example.cab_app_backend.dto.CarRequest;
import com.example.cab_app_backend.exception.DuplicateResourceException;
import com.example.cab_app_backend.exception.ResourceNotFoundException;
import com.example.cab_app_backend.model.Car;
import com.example.cab_app_backend.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public Car addCar(CarRequest request) {

        String normalizedPlate = normalizeLicensePlate(request.getLicensePlate());

        if (carRepository.existsByLicensePlateIgnoreCase(normalizedPlate)) {
            throw new DuplicateResourceException("License plate already exists: " + normalizedPlate);
        }

        Car car = new Car();
        car.setModel(request.getModel().trim());
        car.setLicensePlate(normalizedPlate);
        car.setSeats(request.getSeats());
        car.setCapacity(request.getCapacity());
        car.setStatus(request.getStatus());
        car.setPricePerKm(request.getPricePerKm());
        car.setPhoto(request.getPhoto());

        return carRepository.save(car);
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public Car getCarById(String id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
    }

    public List<Car> getCarsByStatus(int status) {
        return carRepository.findByStatus(status);
    }

    public Car updateCar(String id, CarRequest request) {

        Car existingCar = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));

        String normalizedPlate = normalizeLicensePlate(request.getLicensePlate());

        Optional<Car> carWithSamePlate = carRepository.findByLicensePlateIgnoreCase(normalizedPlate);

        if (carWithSamePlate.isPresent() && !carWithSamePlate.get().getId().equals(id)) {
            throw new DuplicateResourceException("License plate already exists: " + normalizedPlate);
        }

        existingCar.setModel(request.getModel().trim());
        existingCar.setLicensePlate(normalizedPlate);
        existingCar.setSeats(request.getSeats());
        existingCar.setCapacity(request.getCapacity());
        existingCar.setStatus(request.getStatus());
        existingCar.setPricePerKm(request.getPricePerKm());
        existingCar.setPhoto(request.getPhoto());

        return carRepository.save(existingCar);
    }

    public void deleteCar(String id) {

        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Car not found with id: " + id);
        }

        carRepository.deleteById(id);
    }

    public Car updateCarStatusToInUse(String id) {

        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));

        car.setStatus(1);

        return carRepository.save(car);
    }

    public Car updateCarStatusToAvailable(String id) {

        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));

        car.setStatus(0);

        return carRepository.save(car);
    }

    private String normalizeLicensePlate(String licensePlate) {
        return licensePlate.trim().toUpperCase();
    }
}