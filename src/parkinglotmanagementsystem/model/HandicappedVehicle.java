package parkinglotmanagementsystem.model;

/**
 * Handicapped Vehicle - Can park in any spot with special pricing
 * - If parked in HANDICAPPED spot: FREE
 * - Otherwise: RM 2/hour
 */
public class HandicappedVehicle extends Vehicle {
    
    public HandicappedVehicle(String plateNumber) {
        super(plateNumber, VehicleType.HANDICAPPED);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Handicapped vehicles can park in ANY spot type
        return true;
    }
    
    @Override
    public double getParkingRate(ParkingSpot spot) {
        // Special pricing for handicapped vehicles
        if (spot.getSpotType() == SpotType.HANDICAPPED) {
            return 0.0;  // FREE in handicapped spots
        } else {
            return 2.0;  // RM 2/hour in other spots
        }
    }
}
