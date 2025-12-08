package dev.gnomus.parking_control_api.services;

import org.springframework.stereotype.Service;

import dev.gnomus.parking_control_api.repositories.ParkingSpotRepository;

@Service
public class ParkingSpotService {

    final ParkingSpotRepository parkingSpotRepository;

    public ParkingSpotService(ParkingSpotRepository parkingSpotRepository) {
        this.parkingSpotRepository = parkingSpotRepository;
    }
}
