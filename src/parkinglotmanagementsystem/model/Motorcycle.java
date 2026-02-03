package parkinglotmanagementsystem.model;

/**
 * Motorcycle - Can park in COMPACT spots only
 */
public class Motorcycle extends Vehicle {
    
    public Motorcycle(String plateNumber) {
        super(plateNumber, VehicleType.MOTORCYCLE);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Motorcycles can only park in COMPACT spots
        return spotType == SpotType.COMPACT;
    }
    
    @Override
    public double getParkingRate(ParkingSpot spot) {
        // Motorcycles use standard spot rate
        return spot.getHourlyRate();
    }
}
