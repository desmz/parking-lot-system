package parkinglotmanagementsystem.controller;

import parkinglotmanagementsystem.dao.SystemConfigDAO;
import parkinglotmanagementsystem.model.*;
import parkinglotmanagementsystem.service.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for administrative operations
 * Handles system configuration, fine scheme management, and admin queries
 */
public class AdminController {
    
    private SystemConfigDAO configDAO;
    private FineManager fineManager;
    private ParkingService parkingService;
    private TicketService ticketService;
    private PaymentService paymentService;
    private ReservationService reservationService;
    
    public AdminController(FineManager fineManager, PaymentService paymentService,
                          ReservationService reservationService) {
        this.configDAO = new SystemConfigDAO();
        this.fineManager = fineManager;
        this.parkingService = new ParkingService();
        this.ticketService = new TicketService();
        this.paymentService = paymentService;
        this.reservationService = reservationService;
    }
    
    /**
     * Changes the fine calculation scheme
     * This affects FUTURE vehicle entries only
     */
    public boolean changeFineScheme(FineScheme newScheme) {
        // Update system configuration
        boolean configUpdated = configDAO.setFineScheme(newScheme);
        
        if (!configUpdated) {
            System.err.println("Failed to update fine scheme in database");
            return false;
        }
        
        // Update FineManager strategy
        fineManager.setFineStrategy(newScheme);
        
        System.out.println("=== FINE SCHEME CHANGED ===");
        System.out.println("New Scheme: " + newScheme);
        System.out.println("Effective: FUTURE ENTRIES ONLY");
        System.out.println("Existing parked vehicles retain their original scheme");
        
        return true;
    }
    
    /**
     * Gets the current fine scheme
     */
    public FineScheme getCurrentFineScheme() {
        return configDAO.getCurrentFineScheme();
    }
    
    /**
     * Gets occupancy statistics
     */
    public Map<String, Object> getOccupancyStats() {
        Map<String, Object> stats = new HashMap<>();
        
        ParkingLot parkingLot = parkingService.getParkingLot();
        
        stats.put("totalSpots", parkingLot.getTotalSpots());
        stats.put("occupiedSpots", parkingLot.getTotalOccupied());
        stats.put("availableSpots", parkingLot.getTotalSpots() - parkingLot.getTotalOccupied());
        stats.put("globalOccupancyRate", parkingLot.getGlobalOccupancyRate());
        
        // Floor-by-floor breakdown
        Map<Integer, Map<String, Object>> floorStats = new HashMap<>();
        for (Floor floor : parkingLot.getAllFloors()) {
            Map<String, Object> floorData = new HashMap<>();
            floorData.put("totalSpots", floor.getTotalSpots());
            floorData.put("occupiedSpots", floor.getOccupiedCount());
            floorData.put("availableSpots", floor.getTotalSpots() - floor.getOccupiedCount());
            floorData.put("occupancyRate", floor.getOccupancyRate());
            floorStats.put(floor.getFloorNumber(), floorData);
        }
        stats.put("floorStats", floorStats);
        
        return stats;
    }
    
    /**
     * Gets revenue statistics
     */
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> stats = new HashMap<>();
        
        double totalRevenue = paymentService.getTotalRevenue();
        double parkingRevenue = paymentService.getTotalParkingRevenue();
        double fineRevenue = paymentService.getTotalFineRevenue();
        int paymentCount = paymentService.getPaymentCount();
        
        stats.put("totalRevenue", totalRevenue);
        stats.put("parkingRevenue", parkingRevenue);
        stats.put("fineRevenue", fineRevenue);
        stats.put("paymentCount", paymentCount);
        stats.put("averageTransaction", paymentCount > 0 ? totalRevenue / paymentCount : 0.0);
        
        return stats;
    }
    
    /**
     * Gets fine statistics
     */
    public Map<String, Object> getFineStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Fine> unpaidFines = fineManager.getAllUnpaidFines();
        double totalUnpaid = unpaidFines.stream()
            .mapToDouble(Fine::getFineAmount)
            .sum();
        
        stats.put("unpaidFineCount", unpaidFines.size());
        stats.put("totalUnpaidAmount", totalUnpaid);
        stats.put("unpaidFines", unpaidFines);
        
        return stats;
    }
    
    /**
     * Gets currently parked vehicles
     */
    public List<Ticket> getCurrentlyParkedVehicles() {
        return ticketService.getAllParkedVehicles();
    }
    
    /**
     * Gets all unpaid fines
     */
    public List<Fine> getAllUnpaidFines() {
        return fineManager.getAllUnpaidFines();
    }
    
    /**
     * Creates a reservation for a reserved spot
     */
    public Reservation createReservation(String spotId) {
        return reservationService.createReservation(spotId);
    }
    
    /**
     * Cancels a reservation
     */
    public boolean cancelReservation(int reservationId) {
        return reservationService.cancelReservation(reservationId);
    }
    
    /**
     * Gets all active reservations
     */
    public List<Reservation> getActiveReservations() {
        return reservationService.getAllActiveReservations();
    }
    
    /**
     * Gets complete system statistics
     */
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Occupancy
        stats.putAll(getOccupancyStats());
        
        // Revenue
        Map<String, Object> revenueStats = getRevenueStats();
        stats.put("revenue", revenueStats);
        
        // Fines
        Map<String, Object> fineStats = getFineStats();
        stats.put("fines", fineStats);
        
        // Current state
        stats.put("currentlyParked", ticketService.getParkedVehicleCount());
        stats.put("totalTicketsIssued", ticketService.getTotalTicketCount());
        stats.put("activeReservations", reservationService.getActiveReservationCount());
        stats.put("currentFineScheme", getCurrentFineScheme());
        
        return stats;
    }
}
