package parkinglotmanagementsystem.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the entire parking lot with multiple floors
 */
public class ParkingLot {
    
    private int totalFloors;
    private List<Floor> floors;
    
    public ParkingLot(int totalFloors) {
        this.totalFloors = totalFloors;
        this.floors = new ArrayList<>();
        
        // Initialize floors
        for (int i = 1; i <= totalFloors; i++) {
            floors.add(new Floor(i));
        }
    }
    
    /**
     * Adds a parking spot to the appropriate floor
     */
    public void addSpot(ParkingSpot spot) {
        int floorIndex = spot.getFloorNumber() - 1;
        if (floorIndex >= 0 && floorIndex < floors.size()) {
            floors.get(floorIndex).addSpot(spot);
        } else {
            throw new IllegalArgumentException(
                "Invalid floor number: " + spot.getFloorNumber()
            );
        }
    }
    
    /**
     * Finds all available spots suitable for a given vehicle type
     */
    public List<ParkingSpot> findAvailableSpots(VehicleType vehicleType) {
        List<ParkingSpot> availableSpots = new ArrayList<>();
        
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getAllAvailableSpots()) {
                // Check if vehicle can park in this spot type
                if (canVehicleParkInSpot(vehicleType, spot.getSpotType())) {
                    availableSpots.add(spot);
                }
            }
        }
        
        return availableSpots;
    }
    
    /**
     * Checks if a vehicle type can park in a spot type
     */
    private boolean canVehicleParkInSpot(VehicleType vehicleType, SpotType spotType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return spotType == SpotType.COMPACT;
            case CAR:
                return spotType == SpotType.COMPACT || spotType == SpotType.REGULAR;
            case SUV:
                return spotType == SpotType.REGULAR;
            case HANDICAPPED:
                return true; // Can park in any spot
            default:
                return false;
        }
    }
    
    /**
     * Gets a specific floor
     */
    public Floor getFloor(int floorNumber) {
        if (floorNumber >= 1 && floorNumber <= totalFloors) {
            return floors.get(floorNumber - 1);
        }
        return null;
    }
    
    /**
     * Calculates global occupancy rate
     */
    public double getGlobalOccupancyRate() {
        int totalSpots = 0;
        int occupiedSpots = 0;
        
        for (Floor floor : floors) {
            totalSpots += floor.getTotalSpots();
            occupiedSpots += floor.getOccupiedCount();
        }
        
        if (totalSpots == 0) {
            return 0.0;
        }
        
        return (occupiedSpots * 100.0) / totalSpots;
    }
    
    /**
     * Gets total number of spots across all floors
     */
    public int getTotalSpots() {
        return floors.stream()
            .mapToInt(Floor::getTotalSpots)
            .sum();
    }
    
    /**
     * Gets total occupied spots across all floors
     */
    public int getTotalOccupied() {
        return floors.stream()
            .mapToInt(Floor::getOccupiedCount)
            .sum();
    }
    
    // Getters
    
    public int getTotalFloors() {
        return totalFloors;
    }
    
    public List<Floor> getAllFloors() {
        return new ArrayList<>(floors);
    }
    
    @Override
    public String toString() {
        return String.format("Parking Lot: %d floors, %d/%d spots occupied (%.1f%%)",
            totalFloors, getTotalOccupied(), getTotalSpots(), getGlobalOccupancyRate());
    }
}
