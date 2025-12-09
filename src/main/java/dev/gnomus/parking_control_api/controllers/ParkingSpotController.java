package dev.gnomus.parking_control_api.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.gnomus.parking_control_api.dtos.ParkingSpotDto;
import dev.gnomus.parking_control_api.models.ParkingSpotModel;
import dev.gnomus.parking_control_api.services.ParkingSpotService;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*", maxAge = 3600)
@RequestMapping("/parking-spots")
public class ParkingSpotController {
    
    final ParkingSpotService parkingSpotService;

    public ParkingSpotController(ParkingSpotService parkingSpotService) {
        this.parkingSpotService = parkingSpotService;
    }

    @GetMapping
    public ResponseEntity<List<ParkingSpotModel>> getParkingSpots() {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(parkingSpotService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParkingSpotModel> getParkingSpot(@PathVariable UUID id) {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(parkingSpotService.findSpotById(id));
    }

    @PostMapping
    public ResponseEntity<Object> saveParkingSpot(
        @RequestBody @Valid ParkingSpotDto parkingSpotDto) {
        if(parkingSpotService.existsByLicensePlateCar(parkingSpotDto.getLicensePlateCar())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Conflict: License Plate Car is already in use!");
        }
        if(parkingSpotService.existsByParkingSpotNumber(parkingSpotDto.getParkingSpotNumber())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Conflict: Parking Spot is already in use!");
        }
        if(parkingSpotService.existsByApartmentAndBlock(parkingSpotDto.getApartment(), 
            parkingSpotDto.getBlock())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Conflict: Parking Spot already registered for this apartment/block!");
        }
        var parkingSpotModel = new ParkingSpotModel();
        BeanUtils.copyProperties(parkingSpotDto, parkingSpotModel);        
        parkingSpotModel.setRegistrationDate(LocalDateTime.now(java.time.ZoneId.of("UTC")));
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(parkingSpotService.save(parkingSpotModel));
    }
}
