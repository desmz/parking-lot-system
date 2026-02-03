package parkinglotmanagementsystem.model;

/**
 * Car - Can park in COMPACT or REGULAR spots
 */
public class Car extends Vehicle {
    
    public Car(String plateNumber) {
        super(plateNumber, VehicleType.CAR);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Cars can park in COMPACT or REGULAR spots
        return spotType == SpotType.COMPACT || spotType == SpotType.REGULAR;
    }
    
    @Override
    public double getParkingRate(ParkingSpot spot) {
        // Cars use standard spot rate
        return spot.getHourlyRate();
    }
}
