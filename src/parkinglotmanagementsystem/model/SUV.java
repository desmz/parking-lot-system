package parkinglotmanagementsystem.model;

/**
 * SUV/Truck - Can park in REGULAR spots only
 */
public class SUV extends Vehicle {
    
    public SUV(String plateNumber) {
        super(plateNumber, VehicleType.SUV);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // SUVs can only park in REGULAR spots
        return spotType == SpotType.REGULAR;
    }
    
    @Override
    public double getParkingRate(ParkingSpot spot) {
        // SUVs use standard spot rate
        return spot.getHourlyRate();
    }
}
