package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.service.CarService;
import com.example.carins.web.dto.CarDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CarController {

    private final CarService service;

    private final Map<Long, List<ClaimValidityResponse>> claims = new HashMap<>();

    public CarController(CarService service) {
        this.service = service;
    }

    @GetMapping("/cars")
    public List<CarDto> getCars() {
        return service.listCars().stream().map(this::toDto).toList();
    }

    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<?> isInsuranceValid(@PathVariable Long carId, @RequestParam String date) {
        // TODO: validate date format and handle errors consistently
        LocalDate d = LocalDate.parse(date);
        if (d.getYear() < 1980 || d.getYear() > 2027) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Asigurarea nu este valida si este si veche sau inexistenta");
        }
        else {
        boolean valid = service.isInsuranceValid(carId, d);
        if(valid) {
        return ResponseEntity.ok(new InsuranceValidityResponse(carId, d.toString(), valid));
        }
        else {
        	return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Asigurarea nu este valida");
        }
    }
    }
    
    
    @PostMapping("/cars/{carId}/claims")
    public ResponseEntity<?> registerClaim(@PathVariable Long carId, @RequestBody ClaimRequest claimRequest){
    	Car car = service.findById(carId);
    	if(car == null) {
    	    return ResponseEntity.status(HttpStatus.NOT_FOUND)
    	                         .body("Masina cu ID-ul " + carId + " nu exista");
    	}else {
        ClaimValidityResponse response = new ClaimValidityResponse(carId, claimRequest.claimDate, claimRequest.description, claimRequest.amount);
        
        claims.computeIfAbsent(carId, k -> new ArrayList<>()).add(response);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    }
    
    @GetMapping("/cars/{carId}/history")
    public ResponseEntity<?> getHistory(@PathVariable Long carId)
    		{
    		Car car = service.findById(carId);
    		
    		List<ClaimValidityResponse> history = claims.getOrDefault(carId, List.of());
    		
    		return ResponseEntity.ok(history);
    		}
    
    private CarDto toDto(Car c) {
        var o = c.getOwner();
        return new CarDto(c.getId(), c.getVin(), c.getMake(), c.getModel(), c.getYearOfManufacture(),
                o != null ? o.getId() : null,
                o != null ? o.getName() : null,
                o != null ? o.getEmail() : null);
    }

    public record InsuranceValidityResponse(Long carId, String date, boolean valid) {}
    
    public record ClaimRequest(LocalDate claimDate, String description, Long amount) {}
    public record ClaimValidityResponse(Long id, LocalDate claimDate, String description, Long amount) {}
}
