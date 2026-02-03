package parkinglotmanagementsystem.service;

import parkinglotmanagementsystem.dao.VehicleDAO;
import parkinglotmanagementsystem.model.*;
import parkinglotmanagementsystem.util.PlateValidator;

/**
 * Service class for vehicle management
 * Handles vehicle registration and retrieval
 */
public class VehicleService {
    
    private VehicleDAO vehicleDAO;
    
    public VehicleService() {
        this.vehicleDAO = new VehicleDAO();
    }
    
    /**
     * Registers a new vehicle
     * Creates appropriate Vehicle subclass based on type
     */
    public Vehicle registerVehicle(String plateNumber, VehicleType vehicleType) {
        // Validate and normalize plate number
        String normalizedPlate = PlateValidator.validateAndNormalize(plateNumber);
        
        // Check if vehicle already exists
        Vehicle existingVehicle = vehicleDAO.findVehicleByPlate(normalizedPlate);
        if (existingVehicle != null) {
            System.out.println("Vehicle already registered: " + normalizedPlate);
            return existingVehicle;
        }
        
        // Create appropriate vehicle subclass
        Vehicle vehicle = createVehicle(normalizedPlate, vehicleType);
        
        // Save to database
        if (vehicleDAO.insertVehicle(vehicle)) {
            System.out.println("Vehicle registered: " + vehicle);
            return vehicle;
        } else {
            System.err.println("Failed to register vehicle: " + normalizedPlate);
            return null;
        }
    }
    
    /**
     * Gets a vehicle by plate number
     */
    public Vehicle getVehicle(String plateNumber) {
        String normalizedPlate = PlateValidator.validateAndNormalize(plateNumber);
        return vehicleDAO.findVehicleByPlate(normalizedPlate);
    }
    
    /**
     * Checks if a vehicle is registered
     */
    public boolean isVehicleRegistered(String plateNumber) {
        try {
            String normalizedPlate = PlateValidator.validateAndNormalize(plateNumber);
            return vehicleDAO.vehicleExists(normalizedPlate);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Gets total number of registered vehicles
     */
    public int getTotalVehicleCount() {
        return vehicleDAO.getTotalVehicleCount();
    }
    
    /**
     * Creates appropriate Vehicle subclass based on type
     */
    private Vehicle createVehicle(String plateNumber, VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return new Motorcycle(plateNumber);
            case CAR:
                return new Car(plateNumber);
            case SUV:
                return new SUV(plateNumber);
            case HANDICAPPED:
                return new HandicappedVehicle(plateNumber);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
    }
}
