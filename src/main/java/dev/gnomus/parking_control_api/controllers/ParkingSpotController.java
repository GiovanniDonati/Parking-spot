package dev.gnomus.parking_control_api.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
    public ResponseEntity<Page<ParkingSpotModel>> getParkingSpots(
        @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(parkingSpotService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getParkingSpot(@PathVariable(value = "id") UUID id) {
        Optional<ParkingSpotModel> parkingSpotModelOptional = parkingSpotService.findSpotById(id);
        if(!parkingSpotModelOptional.isPresent()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Parking Spot not found.");
        }

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(parkingSpotModelOptional.get());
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteParkingSpot(@PathVariable(value = "id") UUID id) {
        Optional<ParkingSpotModel> parkingSpotModelOptional = parkingSpotService.findSpotById(id);
        if(!parkingSpotModelOptional.isPresent()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Parking Spot not found.");
        }
        parkingSpotService.delete(parkingSpotModelOptional.get());
        return ResponseEntity
            .status(HttpStatus.OK)
            .body("Parking Spot deleted successfully.");
    }

    // Opção de put para atualizar campo a campo
    // @PutMapping("/{id}")
    // public ResponseEntity<Object> updateParkingSpot(
    //     @PathVariable(value = "id") UUID id,
    //     @RequestBody @Valid ParkingSpotDto parkingSpotDto) {
    //     Optional<ParkingSpotModel> parkingSpotModelOptional = parkingSpotService.findSpotById(id);
    //     if(!parkingSpotModelOptional.isPresent()) {
    //         return ResponseEntity
    //             .status(HttpStatus.NOT_FOUND)
    //             .body("Parking Spot not found.");
    //     }
    //     var parkingSpotModel = parkingSpotModelOptional.get();
    //     parkingSpotModel.setParkingSpotNumber(parkingSpotDto.getParkingSpotNumber());
    //     parkingSpotModel.setLicensePlateCar(parkingSpotDto.getLicensePlateCar());
    //     parkingSpotModel.setBrandCar(parkingSpotDto.getBrandCar());
    //     parkingSpotModel.setModelCar(parkingSpotDto.getModelCar());
    //     parkingSpotModel.setColorCar(parkingSpotDto.getColorCar());
    //     parkingSpotModel.setResponsibleName(parkingSpotDto.getResponsibleName());
    //     parkingSpotModel.setApartment(parkingSpotDto.getApartment());
    //     parkingSpotModel.setBlock(parkingSpotDto.getBlock());
    //
    //     return ResponseEntity
    //         .status(HttpStatus.OK)
    //         .body(parkingSpotService.save(parkingSpotModel));
    // }

    // Opção para o put, copiando os dados das entidades
    @PutMapping("/{id}")
    public ResponseEntity<Object> updateParkingSpot(
        @PathVariable(value = "id") UUID id,
        @RequestBody @Valid ParkingSpotDto parkingSpotDto) {
        Optional<ParkingSpotModel> parkingSpotModelOptional = parkingSpotService.findSpotById(id);
        if(!parkingSpotModelOptional.isPresent()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Parking Spot not found.");
        }
        var parkingSpotModel = parkingSpotModelOptional.get();
        BeanUtils.copyProperties(parkingSpotDto, parkingSpotModel);
        parkingSpotModel.setId(parkingSpotModelOptional.get().getId());
        parkingSpotModel.setRegistrationDate(
            parkingSpotModelOptional.get().getRegistrationDate());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(parkingSpotService.save(parkingSpotModel));
    }
}
