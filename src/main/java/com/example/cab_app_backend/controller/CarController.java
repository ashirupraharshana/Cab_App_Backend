package com.example.cab_app_backend.controller;

import com.example.cab_app_backend.dto.CarRequest;
import com.example.cab_app_backend.model.Car;
import com.example.cab_app_backend.service.CarService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/cars")
@Validated
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @PostMapping("/add")
    public ResponseEntity<Car> addCar(@Valid @RequestBody CarRequest request) {
        Car savedCar = carService.addCar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Car>> getAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Car> getCarById(@PathVariable String id) {
        return ResponseEntity.ok(carService.getCarById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Car>> getCarsByStatus(
            @PathVariable @Min(0) @Max(2) int status
    ) {
        return ResponseEntity.ok(carService.getCarsByStatus(status));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Car> updateCar(
            @PathVariable String id,
            @Valid @RequestBody CarRequest request
    ) {
        return ResponseEntity.ok(carService.updateCar(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable String id) {
        carService.deleteCar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/updateStatus/{id}")
    public ResponseEntity<Car> updateCarStatus(@PathVariable String id) {
        return ResponseEntity.ok(carService.updateCarStatusToInUse(id));
    }

    @PutMapping("/updateStatusToAvailable/{id}")
    public ResponseEntity<Car> updateCarStatusToAvailable(@PathVariable String id) {
        return ResponseEntity.ok(carService.updateCarStatusToAvailable(id));
    }
}