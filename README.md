# Parking Spot

Parking spot control system for a condominium/apartment building, managing spots/vehicles per resident.

## *UseCases*

- Check all occupied spots.
- Verify details for the specific parking space. 
- Register new residents for a parking space.
- Update resident information for a parking spot. 
- Unassign resident from a parking spot. 

## *Endpoints:*

- #### **GET:** */parking-spot* <- Get All Parking Spots
- #### **GET:** */parking-spot/{id}* <- Get a specific Parking Spot
- #### **POST:** */parking-spot* <- Create new Parking Spot
- #### **PUT:** */parking-spot/{id}* <- Update a specific Parking Spot
- #### **DELETE:** */parking-spot{id}* <- Delete a specific Parking Spot

### *Current Attributes:*

    {
        parkingSpotNumber: string,
        licensePlateCar: string,
        brandCar: string,
        modelCar: string,
        colorCar: string,
        responsibleName: string,
        apartment: string,
        block: string
    }

### *Project Evolution:*
* Insert search parameters, filters, and specifications.
* Study relationships between JPA entities.
* Create separate entities from the ParkingSpot entity.
* Understand the possible configurations.
* Understand architecture and microservices.
