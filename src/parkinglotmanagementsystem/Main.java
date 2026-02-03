package parkinglotmanagementsystem;

import parkinglotmanagementsystem.controller.*;
import parkinglotmanagementsystem.dao.DatabaseManager;
import parkinglotmanagementsystem.model.*;
import parkinglotmanagementsystem.service.*;
import parkinglotmanagementsystem.strategy.*;
import parkinglotmanagementsystem.ui.MainFrame;
import parkinglotmanagementsystem.util.PlateValidator;
import parkinglotmanagementsystem.util.TimeUtil;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Main entry point for Parking Lot Management System
 * Supports both GUI mode and Console testing mode
 */
public class Main {

    public static void main(String[] args) {
        // Check if GUI mode is requested
        if (args.length > 0 && args[0].equals("--gui")) {
            launchGUI();
        } else if (args.length > 0 && args[0].equals("--test")) {
            // runConsoleModeTests();
        } else {
            // Default: Show option dialog
            // showModeSelection();
        }
    }

    // /**
    //  * Shows dialog to select mode
    //  */
    // private static void showModeSelection() {
    //     try {
    //         UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    //     } catch (Exception e) {
    //         // Ignore
    //     }

    //     String[] options = { "Launch GUI", "Run Tests (Console)", "Exit" };
    //     int choice = JOptionPane.showOptionDialog(
    //             null,
    //             "Parking Lot Management System\n\nPlease select mode:",
    //             "System Startup",
    //             JOptionPane.YES_NO_CANCEL_OPTION,
    //             JOptionPane.QUESTION_MESSAGE,
    //             null,
    //             options,
    //             options[0]);

    //     switch (choice) {
    //         case 0: // GUI
    //             launchGUI();
    //             break;
    //         case 1: // Console Tests
    //             runConsoleModeTests();
    //             break;
    //         default: // Exit
    //             System.exit(0);
    //     }
    // }

    // /**
    //  * Launches the Swing GUI
    //  */
    private static void launchGUI() {
        System.out.println("=".repeat(60));
        System.out.println("PARKING LOT MANAGEMENT SYSTEM - GUI MODE");
        System.out.println("=".repeat(60));
        System.out.println("Launching graphical user interface...");
        System.out.println();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Initialize services
            ParkingService parkingService = new ParkingService();
            parkingService.initializeParkingLot();

            FineManager fineManager = new FineManager();
            PaymentService paymentService = new PaymentService(fineManager);
            ReservationService reservationService = new ReservationService(parkingService);

            // Initialize controllers
            AdminController adminController = new AdminController(fineManager, paymentService, reservationService);
            ReportController reportController = new ReportController(adminController);
            EntryController entryController = new EntryController(reservationService, fineManager);
            ExitController exitController = new ExitController(fineManager, paymentService);

            // Create and show main frame
            MainFrame frame = new MainFrame(entryController, exitController,
                    adminController, reportController,
                    fineManager, paymentService);
            frame.setVisible(true);
        });
    }

    // /**
    //  * Runs console mode tests (Phase 5 comprehensive tests)
    //  */
    // private static void runConsoleModeTests() {
    //     System.out.println("=".repeat(60));
    //     System.out.println("PARKING LOT MANAGEMENT SYSTEM - CONSOLE TEST MODE");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Initialize database
    //     DatabaseManager dbManager = DatabaseManager.getInstance();

    //     // Initialize services
    //     ParkingService parkingService = new ParkingService();
    //     VehicleService vehicleService = new VehicleService();
    //     TicketService ticketService = new TicketService();

    //     // Initialize Phase 4 components
    //     FineManager fineManager = new FineManager();
    //     PaymentService paymentService = new PaymentService(fineManager);

    //     // Initialize Phase 5 components
    //     ReservationService reservationService = new ReservationService(parkingService);
    //     AdminController adminController = new AdminController(fineManager, paymentService, reservationService);
    //     ReportController reportController = new ReportController(adminController);

    //     // Initialize controllers
    //     EntryController entryController = new EntryController(reservationService, fineManager);
    //     ExitController exitController = new ExitController(fineManager, paymentService);

    //     // Initialize parking lot structure
    //     parkingService.initializeParkingLot();

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("COMPREHENSIVE SYSTEM TESTS");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Test 1: System Summary Before Operations
    //     System.out.println(reportController.generateSystemSummary());

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("TESTING RESERVATION SYSTEM");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Test 2: Reservation Management
    //     testReservationManagement(adminController, reportController, parkingService);

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("TESTING PARKING WITH RESERVATIONS");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Test 3: Park vehicles (some with reservations)
    //     testParkingOperations(entryController, exitController, adminController);

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("TESTING FINE SCHEME CHANGE");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Test 4: Fine Scheme Management
    //     testFineSchemeManagement(adminController);

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("COMPREHENSIVE REPORTS");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     // Test 5: Generate All Reports
    //     System.out.println(reportController.generateOccupancyReport());
    //     System.out.println(reportController.generateCurrentlyParkedReport());
    //     System.out.println(reportController.generateRevenueReport());
    //     System.out.println(reportController.generateFineReport());
    //     System.out.println(reportController.generateReservationReport());

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("FINAL SYSTEM SUMMARY");
    //     System.out.println("=".repeat(60));
    //     System.out.println();

    //     System.out.println(reportController.generateSystemSummary());

    //     // Close database connection
    //     dbManager.closeConnection();

    //     System.out.println();
    //     System.out.println("=".repeat(60));
    //     System.out.println("TESTING COMPLETED");
    //     System.out.println("=".repeat(60));
    // }

    // /**
    //  * Test reservation management
    //  */
    // private static void testReservationManagement(AdminController adminController,
    //         ReportController reportController,
    //         ParkingService parkingService) {
    //     System.out.println("Testing Reservation System...\n");

    //     // Find reserved spots
    //     List<ParkingSpot> allSpots = parkingService.getAllSpots();
    //     List<ParkingSpot> reservedSpots = allSpots.stream()
    //             .filter(spot -> spot.getSpotType() == SpotType.RESERVED)
    //             .limit(3)
    //             .toList();

    //     if (reservedSpots.isEmpty()) {
    //         System.out.println("No RESERVED spots found");
    //         return;
    //     }

    //     // Create reservations
    //     System.out.println("Creating reservations for RESERVED spots...");
    //     for (int i = 0; i < Math.min(2, reservedSpots.size()); i++) {
    //         ParkingSpot spot = reservedSpots.get(i);
    //         Reservation res = adminController.createReservation(spot.getSpotId());
    //         if (res != null) {
    //             System.out.println("  Created: " + res);
    //         }
    //     }

    //     System.out.println();
    //     System.out.println("Active Reservations:");
    //     List<Reservation> activeReservations = adminController.getActiveReservations();
    //     activeReservations.forEach(System.out::println);
    //     System.out.println();
    // }

    // /**
    //  * Test parking operations with payment
    //  */
    // private static void testParkingOperations(EntryController entryController,
    //         ExitController exitController,
    //         AdminController adminController) {
    //     System.out.println("Parking several vehicles and processing exits...\n");

    //     // Test data
    //     String[][] vehicles = {
    //             { "GHI1234", "CAR" },
    //             { "JKL5678", "MOTORCYCLE" },
    //             { "MNO9012", "SUV" }
    //     };

    //     for (String[] vehicleData : vehicles) {
    //         String plate = vehicleData[0];
    //         VehicleType type = VehicleType.valueOf(vehicleData[1]);

    //         // Find suitable spot
    //         List<ParkingSpot> spots = entryController.findSuitableSpots(type);
    //         if (!spots.isEmpty()) {
    //             ParkingSpot spot = spots.get(0);

    //             // Park vehicle
    //             System.out.println("Parking " + plate + " (" + type + ")");
    //             Ticket ticket = entryController.parkVehicle(plate, type, spot.getSpotId());

    //             if (ticket != null) {
    //                 System.out.println("  Success! Ticket: " + ticket.getTicketId());
    //                 System.out.println();
    //             }
    //         }
    //     }

    //     // Exit first vehicle
    //     System.out.println("Processing exit for GHI1234...");
    //     Map<String, Object> bill = exitController.calculateBill("GHI1234");
    //     if (!bill.containsKey("error")) {
    //         Payment payment = exitController.processExit("GHI1234", PaymentMethod.CASH);
    //         if (payment != null) {
    //             System.out.println("  Payment successful: RM " +
    //                     String.format("%.2f", payment.getTotalAmount()));
    //         }
    //     }
    //     System.out.println();
    // }

    // /**
    //  * Test fine scheme management
    //  */
    // private static void testFineSchemeManagement(AdminController adminController) {
    //     System.out.println("Testing Fine Scheme Management...\n");

    //     // Check current scheme
    //     FineScheme currentScheme = adminController.getCurrentFineScheme();
    //     System.out.println("Current Fine Scheme: " + currentScheme);
    //     System.out.println();

    //     // Change to PROGRESSIVE
    //     System.out.println("Changing fine scheme to PROGRESSIVE...");
    //     boolean changed = adminController.changeFineScheme(FineScheme.PROGRESSIVE);
    //     if (changed) {
    //         System.out.println("Scheme change successful!");
    //         System.out.println("New scheme: " + adminController.getCurrentFineScheme());
    //     }
    //     System.out.println();

    //     // Change to HOURLY
    //     System.out.println("Changing fine scheme to HOURLY...");
    //     changed = adminController.changeFineScheme(FineScheme.HOURLY);
    //     if (changed) {
    //         System.out.println("Scheme change successful!");
    //         System.out.println("New scheme: " + adminController.getCurrentFineScheme());
    //     }
    //     System.out.println();
    // }

    // /**
    //  * Test fine calculation strategies
    //  */
    // private static void testFineStrategies(FineManager fineManager) {
    //     System.out.println("Testing Fine Calculation Strategies...\n");

    //     FineCalculationStrategy[] strategies = {
    //             new FixedFineStrategy(),
    //             new ProgressiveFineStrategy(),
    //             new HourlyFineStrategy()
    //     };

    //     long[] testHours = { 20, 25, 30, 50, 75, 100 };

    //     for (FineCalculationStrategy strategy : strategies) {
    //         System.out.println("Strategy: " + strategy.getStrategyName());
    //         System.out.println(strategy);
    //         System.out.println();

    //         System.out.printf("%-15s %-20s%n", "Hours Parked", "Fine Amount");
    //         System.out.println("-".repeat(35));

    //         for (long hours : testHours) {
    //             double fine = strategy.calculateFine(hours, FineType.OVERSTAY);
    //             System.out.printf("%-15d RM %.2f%n", hours, fine);
    //         }
    //         System.out.println();
    //     }
    // }

    // /**
    //  * Test parking and overstay scenario with payment
    //  */
    // private static void testParkingAndOverstay(EntryController entryController,
    //         ExitController exitController,
    //         TicketService ticketService) {
    //     System.out.println("Test: Park vehicle and simulate overstay\n");

    //     // Park a vehicle
    //     List<ParkingSpot> spots = entryController.findSuitableSpots(VehicleType.CAR);
    //     if (spots.isEmpty()) {
    //         System.out.println("No available spots");
    //         return;
    //     }

    //     String testPlate = "DEF5678";
    //     ParkingSpot spot = spots.get(0);

    //     Ticket ticket = entryController.parkVehicle(testPlate, VehicleType.CAR, spot.getSpotId());

    //     if (ticket == null) {
    //         System.out.println("Failed to park vehicle");
    //         return;
    //     }

    //     System.out.println("Vehicle parked successfully");
    //     System.out.println("Simulating 26-hour parking...\n");

    //     // Simulate overstay by modifying entry time (for testing)
    //     // In real scenario, this would happen naturally
    //     LocalDateTime simulatedEntry = TimeUtil.now().minusHours(26);
    //     ticket.getEntryTime(); // Just access to show it exists

    //     // For simulation, we'll just proceed with normal bill calculation
    //     // which will use actual current time

    //     System.out.println("Calculating bill...\n");
    //     Map<String, Object> bill = exitController.calculateBill(testPlate);

    //     if (!bill.containsKey("error")) {
    //         String billSummary = exitController.getBillSummary(bill);
    //         System.out.println(billSummary);

    //         // Process payment
    //         System.out.println("Processing payment with CASH...\n");
    //         Payment payment = exitController.processExit(testPlate, PaymentMethod.CASH);

    //         if (payment != null) {
    //             String receipt = exitController.generateReceipt(payment, bill);
    //             System.out.println(receipt);
    //         }
    //     } else {
    //         System.out.println("Error: " + bill.get("error"));
    //     }
    // }

    // /**
    //  * Test unpaid fines carrying over to next visit
    //  */
    // private static void testUnpaidFinesCarryover(EntryController entryController,
    //         ExitController exitController) {
    //     System.out.println("Test: Unpaid fines carry over\n");

    //     // This test would require:
    //     // 1. Park vehicle with fine
    //     // 2. Exit WITHOUT paying (not implemented - always pays)
    //     // 3. Park again
    //     // 4. Exit and see old fine in bill

    //     System.out.println("Note: Full unpaid fine carryover test requires");
    //     System.out.println("exit-without-payment feature (future enhancement)");
    //     System.out.println();
    // }

    // /**
    //  * Test revenue reporting
    //  */
    // private static void testRevenueReporting(PaymentService paymentService) {
    //     System.out.println("Revenue Summary:\n");
    //     System.out.printf("Total Parking Revenue: RM %.2f%n",
    //             paymentService.getTotalParkingRevenue());
    //     System.out.printf("Total Fine Revenue: RM %.2f%n",
    //             paymentService.getTotalFineRevenue());
    //     System.out.printf("Grand Total Revenue: RM %.2f%n",
    //             paymentService.getTotalRevenue());
    //     System.out.printf("Total Transactions: %d%n",
    //             paymentService.getPaymentCount());
    // }

    // /**
    //  * Test vehicle registration
    //  */
    // private static void testVehicleRegistration(VehicleService vehicleService) {
    //     System.out.println("Testing Vehicle Registration...\n");

    //     String[] testPlates = { "ABC1234", "WXY9876", "JKL5678", "PQR3456" };
    //     VehicleType[] testTypes = { VehicleType.CAR, VehicleType.MOTORCYCLE,
    //             VehicleType.SUV, VehicleType.HANDICAPPED };

    //     for (int i = 0; i < testPlates.length; i++) {
    //         System.out.printf("Registering: %s as %s%n", testPlates[i], testTypes[i]);
    //         Vehicle vehicle = vehicleService.registerVehicle(testPlates[i], testTypes[i]);
    //         if (vehicle != null) {
    //             System.out.println("  ✓ Success: " + vehicle);
    //         } else {
    //             System.out.println("  ✗ Failed");
    //         }
    //         System.out.println();
    //     }

    //     // Test duplicate registration
    //     System.out.println("Testing duplicate registration...");
    //     Vehicle duplicate = vehicleService.registerVehicle("ABC1234", VehicleType.CAR);
    //     System.out.println("  Result: " + (duplicate != null ? "Returned existing vehicle" : "Failed"));
    //     System.out.println();
    // }

    // /**
    //  * Test vehicle entry process
    //  */
    // private static void testVehicleEntry(EntryController entryController) {
    //     System.out.println("Testing Vehicle Entry Process...\n");

    //     // Test Case 1: Car parking in compact spot
    //     System.out.println("Test 1: Parking CAR in COMPACT spot");
    //     List<ParkingSpot> compactSpots = entryController.findSuitableSpots(VehicleType.CAR);
    //     if (!compactSpots.isEmpty()) {
    //         ParkingSpot spot = compactSpots.get(0);
    //         Ticket ticket = entryController.parkVehicle("ABC1234", VehicleType.CAR, spot.getSpotId());
    //         System.out.println("Result: " + (ticket != null ? "SUCCESS" : "FAILED"));
    //     }
    //     System.out.println();

    //     // Test Case 2: Motorcycle parking
    //     System.out.println("Test 2: Parking MOTORCYCLE");
    //     List<ParkingSpot> motorcycleSpots = entryController.findSuitableSpots(VehicleType.MOTORCYCLE);
    //     if (!motorcycleSpots.isEmpty()) {
    //         ParkingSpot spot = motorcycleSpots.get(0);
    //         Ticket ticket = entryController.parkVehicle("WXY9876", VehicleType.MOTORCYCLE, spot.getSpotId());
    //         System.out.println("Result: " + (ticket != null ? "SUCCESS" : "FAILED"));
    //     }
    //     System.out.println();

    //     // Test Case 3: SUV parking
    //     System.out.println("Test 3: Parking SUV");
    //     List<ParkingSpot> suvSpots = entryController.findSuitableSpots(VehicleType.SUV);
    //     if (!suvSpots.isEmpty()) {
    //         ParkingSpot spot = suvSpots.get(0);
    //         Ticket ticket = entryController.parkVehicle("JKL5678", VehicleType.SUV, spot.getSpotId());
    //         System.out.println("Result: " + (ticket != null ? "SUCCESS" : "FAILED"));
    //     }
    //     System.out.println();

    //     // Test Case 4: Handicapped vehicle parking
    //     System.out.println("Test 4: Parking HANDICAPPED vehicle");
    //     List<ParkingSpot> handicappedSpots = entryController.findSuitableSpots(VehicleType.HANDICAPPED);
    //     if (!handicappedSpots.isEmpty()) {
    //         ParkingSpot spot = handicappedSpots.get(0);
    //         Ticket ticket = entryController.parkVehicle("PQR3456", VehicleType.HANDICAPPED, spot.getSpotId());
    //         System.out.println("Result: " + (ticket != null ? "SUCCESS" : "FAILED"));
    //     }
    //     System.out.println();
    // }
}
