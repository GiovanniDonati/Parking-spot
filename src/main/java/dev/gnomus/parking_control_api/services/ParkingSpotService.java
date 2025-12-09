package dev.gnomus.parking_control_api.services;

import org.springframework.stereotype.Service;

import dev.gnomus.parking_control_api.models.ParkingSpotModel;
import dev.gnomus.parking_control_api.repositories.ParkingSpotRepository;
import jakarta.transaction.Transactional;

@Service
public class ParkingSpotService {

    final ParkingSpotRepository parkingSpotRepository;

    public ParkingSpotService(ParkingSpotRepository parkingSpotRepository) {
        this.parkingSpotRepository = parkingSpotRepository;
    }

    @Transactional
    public ParkingSpotModel save(ParkingSpotModel parkingSpotModel) {
        return parkingSpotRepository.save(parkingSpotModel);
    }
}
