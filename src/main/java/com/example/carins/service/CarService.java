package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.web.CarController.ClaimRequest;
import com.example.carins.web.CarController.ClaimValidityResponse;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;
    
    public CarService(CarRepository carRepository, InsurancePolicyRepository policyRepository) {
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
    }

    public List<Car> listCars() {
        return carRepository.findAll();
    }
    
    public Car findById(Long carId) throws EntityNotFoundException {
    	return carRepository.findById(carId).orElseThrow(() -> new EntityNotFoundException("Car " + carId + " not found"));
    }
    public boolean isInsuranceValid(Long carId, LocalDate date) {
        if (carId == null || date == null) {
        	new ResponseEntity<>("Masina nu este adaugata", HttpStatus.NOT_FOUND);
        	return false;
        }
        else {
        // TODO: optionally throw NotFound if car does not exist
        return policyRepository.existsActiveOnDate(carId, date);
        }
    }
    
    
}
