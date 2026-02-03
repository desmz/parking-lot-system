package parkinglotmanagementsystem.service;

import parkinglotmanagementsystem.dao.SystemConfigDAO;
import parkinglotmanagementsystem.dao.TicketDAO;
import parkinglotmanagementsystem.model.FineScheme;
import parkinglotmanagementsystem.model.Ticket;
import parkinglotmanagementsystem.util.TicketGenerator;
import parkinglotmanagementsystem.util.TimeUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for ticket management
 * Handles ticket creation, retrieval, and exit processing
 */
public class TicketService {
    
    private TicketDAO ticketDAO;
    private SystemConfigDAO configDAO;
    
    public TicketService() {
        this.ticketDAO = new TicketDAO();
        this.configDAO = new SystemConfigDAO();
    }
    
    /**
     * Creates a new parking ticket
     * Records the current fine scheme at entry time
     */
    public Ticket createTicket(String plateNumber, String spotId) {
        // Check if vehicle is already parked
        if (isVehicleParked(plateNumber)) {
            System.err.println("Vehicle is already parked: " + plateNumber);
            return null;
        }
        
        // Generate ticket ID
        String ticketId = TicketGenerator.generateTicketId(plateNumber);
        
        // Get current entry time
        LocalDateTime entryTime = TimeUtil.now();
        
        // Get current fine scheme (this scheme will be locked for this ticket)
        FineScheme currentScheme = configDAO.getCurrentFineScheme();
        
        // Create ticket object
        Ticket ticket = new Ticket(ticketId, plateNumber, spotId, entryTime, currentScheme);
        
        // Save to database
        if (ticketDAO.insertTicket(ticket)) {
            System.out.println("Ticket created: " + ticketId);
            return ticket;
        } else {
            System.err.println("Failed to create ticket for: " + plateNumber);
            return null;
        }
    }
    
    /**
     * Gets the active ticket for a vehicle
     */
    public Ticket getActiveTicket(String plateNumber) {
        return ticketDAO.findActiveTicket(plateNumber);
    }
    
    /**
     * Gets a ticket by ticket ID
     */
    public Ticket getTicketById(String ticketId) {
        return ticketDAO.findTicketById(ticketId);
    }
    
    /**
     * Closes a ticket by recording exit time
     */
    public boolean closeTicket(String ticketId, LocalDateTime exitTime) {
        // Update exit time in database
        boolean updated = ticketDAO.updateExitTime(ticketId, exitTime);
        
        if (updated) {
            System.out.println("Ticket closed: " + ticketId);
        } else {
            System.err.println("Failed to close ticket: " + ticketId);
        }
        
        return updated;
    }
    
    /**
     * Closes a ticket with current time
     */
    public boolean closeTicket(String ticketId) {
        return closeTicket(ticketId, TimeUtil.now());
    }
    
    /**
     * Gets all tickets for a specific plate number
     */
    public List<Ticket> getTicketHistory(String plateNumber) {
        return ticketDAO.getTicketsByPlate(plateNumber);
    }
    
    /**
     * Gets all currently parked vehicles (active tickets)
     */
    public List<Ticket> getAllParkedVehicles() {
        return ticketDAO.getAllActiveTickets();
    }
    
    /**
     * Checks if a vehicle is currently parked
     */
    public boolean isVehicleParked(String plateNumber) {
        return ticketDAO.isVehicleParked(plateNumber);
    }
    
    /**
     * Gets count of currently parked vehicles
     */
    public int getParkedVehicleCount() {
        return ticketDAO.getActiveTicketCount();
    }
    
    /**
     * Gets total number of tickets ever issued
     */
    public int getTotalTicketCount() {
        return ticketDAO.getTotalTicketCount();
    }
    
    /**
     * Calculates parking duration in hours for a ticket
     */
    public long calculateDuration(Ticket ticket) {
        if (ticket.getExitTime() == null) {
            // Use current time if not exited yet
            return TimeUtil.calculateDurationHours(ticket.getEntryTime(), TimeUtil.now());
        } else {
            return TimeUtil.calculateDurationHours(ticket.getEntryTime(), ticket.getExitTime());
        }
    }
}
