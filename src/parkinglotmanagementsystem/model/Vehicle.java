package parkinglotmanagementsystem.model;

/**
 * Abstract base class for all vehicle types
 */
public abstract class Vehicle {
    
    protected String plateNumber;
    protected VehicleType vehicleType;
    
    /**
     * Constructor for Vehicle
     */
    public Vehicle(String plateNumber, VehicleType vehicleType) {
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
    }
    
    /**
     * Checks if this vehicle can park in a given spot type
     * Implemented by subclasses based on vehicle-specific rules
     */
    public abstract boolean canParkIn(SpotType spotType);
    
    /**
     * Gets the parking fee rate for this vehicle in a given spot
     * Implemented by subclasses for special pricing (e.g., handicapped discount)
     */
    public abstract double getParkingRate(ParkingSpot spot);
    
    // Getters
    
    public String getPlateNumber() {
        return plateNumber;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    @Override
    public String toString() {
        return String.format("Vehicle[Plate=%s, Type=%s]", plateNumber, vehicleType);
    }
}
