# Class Diagram

## Parking Lot Management System - Complete Class Structure

---

## Package Overview

```
parkinglotmanagementsystem/
├── model/              (17 classes, 6 enums)
├── dao/                (8 classes)
├── service/            (7 classes)
├── controller/         (4 classes)
├── ui/                 (5 classes)
├── observer/           (1 interface, 1 enum)
├── strategy/           (1 interface, 3 implementations)
└── util/               (4 classes)
```

---

## Core Domain Model Classes

### **1. Vehicle Hierarchy** (Template Method Pattern)

```java
<<abstract>>
Vehicle
─────────────────────────────
- plateNumber: String
- vehicleType: VehicleType
─────────────────────────────
+ Vehicle(plateNumber, vehicleType)
+ canParkIn(spotType: SpotType): boolean  // Template method
+ getParkingRate(spot: ParkingSpot): double  // Template method
+ getPlateNumber(): String
+ getVehicleType(): VehicleType
─────────────────────────────
         ▲
         │
    ┌────┴────┬────────┬─────────┐
    │         │        │         │
Motorcycle   Car      SUV   HandicappedVehicle
```

**Motorcycle**
```java
+ canParkIn(spotType): boolean
  → Returns: spotType == COMPACT
```

**Car**
```java
+ canParkIn(spotType): boolean
  → Returns: spotType == COMPACT || spotType == REGULAR
```

**SUV**
```java
+ canParkIn(spotType): boolean
  → Returns: spotType == REGULAR
```

**HandicappedVehicle** (Override)
```java
+ canParkIn(spotType): boolean
  → Returns: true (can park anywhere)

+ getParkingRate(spot): double
  → Returns: spot.getSpotType() == HANDICAPPED ? 0.0 : 2.0
```

---

### **2. Parking Structure Classes**

**ParkingSpot**
```java
─────────────────────────────
- spotId: String
- floorNumber: int
- rowNumber: int
- spotNumber: int
- spotType: SpotType
- hourlyRate: double
- status: SpotStatus
- currentPlateNumber: String
─────────────────────────────
+ isAvailable(): boolean
+ allocate(plateNumber: String): void
+ release(): void
+ getHourlyRate(): double
+ getSpotType(): SpotType
```

**Floor**
```java
─────────────────────────────
- floorNumber: int
- spots: List<ParkingSpot>
─────────────────────────────
+ getAvailableSpots(): List<ParkingSpot>
+ getOccupiedCount(): int
+ getTotalSpots(): int
+ getOccupancyRate(): double
```

**ParkingLot** (Composite)
```java
─────────────────────────────
- floors: Map<Integer, Floor>
─────────────────────────────
+ addFloor(floor: Floor): void
+ getTotalSpots(): int
+ getTotalOccupied(): int
+ getGlobalOccupancyRate(): double
+ getAllFloors(): List<Floor>
```

---

### **3. Transaction Classes**

**Ticket**
```java
─────────────────────────────
- ticketId: String              // T-PLATE-TIMESTAMP
- plateNumber: String
- spotId: String
- entryTime: LocalDateTime
- exitTime: LocalDateTime       // null if active
- fineScheme: FineScheme        // LOCKED at creation
─────────────────────────────
+ isActive(): boolean
+ hasExited(): boolean
+ recordExit(exitTime: LocalDateTime): void
+ getFineScheme(): FineScheme   // Returns IMMUTABLE scheme
```

**Fine**
```java
─────────────────────────────
- fineId: int
- plateNumber: String
- ticketId: String
- fineType: FineType
- fineAmount: double
- fineScheme: FineScheme        // Scheme used for this fine
- isPaid: boolean
- createdAt: LocalDateTime
─────────────────────────────
+ markAsPaid(): void
+ getFineAmount(): double
```

**Payment**
```java
─────────────────────────────
- paymentId: int
- ticketId: String
- parkingFee: double
- fineAmount: double
- totalAmount: double
- paymentMethod: PaymentMethod
- paymentTime: LocalDateTime
─────────────────────────────
+ getTotalAmount(): double
```

**Reservation**
```java
─────────────────────────────
- reservationId: int
- spotId: String
- plateNumber: String           // null if unassigned
- reservedAt: LocalDateTime
- isActive: boolean
─────────────────────────────
+ assignToVehicle(plate: String): void
+ markAsUsed(): void
+ isAvailable(): boolean
```

---

## Enumerations

**VehicleType**
```java
enum VehicleType {
    MOTORCYCLE,
    CAR,
    SUV,
    HANDICAPPED
}
```

**SpotType**
```java
enum SpotType {
    COMPACT,
    REGULAR,
    HANDICAPPED,
    RESERVED
}
```

**SpotStatus**
```java
enum SpotStatus {
    AVAILABLE,
    OCCUPIED
}
```

**FineScheme**
```java
enum FineScheme {
    FIXED,
    PROGRESSIVE,
    HOURLY
}
```

**FineType**
```java
enum FineType {
    OVERSTAY,
    RESERVED_MISUSE
}
```

**PaymentMethod**
```java
enum PaymentMethod {
    CASH,
    CARD
}
```

---

## Design Patterns

### **Strategy Pattern** (Fine Calculation)

```java
<<interface>>
FineCalculationStrategy
─────────────────────────────
+ calculateFine(hoursParked: long, fineType: FineType): double
+ getStrategyName(): String
─────────────────────────────
         ▲
         │
    ┌────┴────┬─────────────┬─────────────┐
    │         │             │             │
FixedFine  Progressive  HourlyFine   [Future strategies]
Strategy    Strategy      Strategy

FixedFineStrategy:
  → Overstay: RM 50 (flat)
  → Reserved misuse: RM 50

ProgressiveFineStrategy:
  → 24-48h: RM 50
  → 48-72h: RM 150
  → 72-96h: RM 300
  → 96+h: RM 500

HourlyFineStrategy:
  → RM 20 per hour over 24h
```

### **Observer Pattern** (Real-time Updates)

```java
<<interface>>
ParkingEventListener
─────────────────────────────
+ onParkingEvent(eventType: ParkingEventType, eventData: Object): void
─────────────────────────────
         ▲
         │ implements
    ┌────┴────┬─────────────┐
    │         │             │
AdminPanel  ReportPanel  ExitPanel


enum ParkingEventType {
    VEHICLE_ENTERED,
    VEHICLE_EXITED,
    FINE_GENERATED,
    FINE_PAID,
    PAYMENT_PROCESSED,
    REVENUE_UPDATED,
    SPOT_STATUS_CHANGED,
    OCCUPANCY_CHANGED
}
```

**Subjects (Observable)**:
```java
FineManager
─────────────────────────────
- listeners: List<ParkingEventListener>
- strategies: Map<FineScheme, FineCalculationStrategy>
- currentStrategy: FineCalculationStrategy
─────────────────────────────
+ addListener(listener: ParkingEventListener): void
+ removeListener(listener: ParkingEventListener): void
- notifyListeners(eventType, data): void
+ detectAndGenerateFines(...): List<Fine>
+ setFineStrategy(scheme: FineScheme): void

PaymentService
─────────────────────────────
- listeners: List<ParkingEventListener>
─────────────────────────────
+ addListener(listener: ParkingEventListener): void
+ removeListener(listener: ParkingEventListener): void
- notifyListeners(eventType, data): void
+ processPayment(...): Payment
```

---

## Data Access Layer (DAO Pattern)

```java
<<Singleton>>
DatabaseManager
─────────────────────────────
- instance: DatabaseManager
- connection: Connection
─────────────────────────────
+ getInstance(): DatabaseManager
+ getConnection(): Connection
+ initializeDatabase(): void
+ resetDatabase(): void
+ closeConnection(): void
─────────────────────────────

All DAO classes follow this pattern:
─────────────────────────────
- connection: Connection
─────────────────────────────
+ insert*(object): boolean
+ update*(object): boolean
+ find*(id): Object
+ getAll*(): List<Object>
+ delete*(id): boolean
─────────────────────────────

DAOs:
• ParkingSpotDAO
• VehicleDAO
• TicketDAO
• FineDAO
• PaymentDAO
• ReservationDAO
• SystemConfigDAO
```

---

## Service Layer (Business Logic)

```java
ParkingService
─────────────────────────────
- parkingLot: ParkingLot
- parkingSpotDAO: ParkingSpotDAO
─────────────────────────────
+ initializeParkingLot(): void
+ loadParkingLot(): void
+ getAllSpots(): List<ParkingSpot>
+ getAvailableSpotsByType(type: SpotType): List<ParkingSpot>
+ getSuitableSpots(vehicleType: VehicleType): List<ParkingSpot>
+ allocateSpot(spotId: String, plate: String): boolean
+ releaseSpot(spotId: String): boolean
+ getSpotById(spotId: String): ParkingSpot


VehicleService
─────────────────────────────
- vehicleDAO: VehicleDAO
─────────────────────────────
+ registerVehicle(plate: String, type: VehicleType): Vehicle
+ getVehicle(plate: String): Vehicle
+ isVehicleRegistered(plate: String): boolean


TicketService
─────────────────────────────
- ticketDAO: TicketDAO
- systemConfigDAO: SystemConfigDAO
─────────────────────────────
+ createTicket(plate: String, spotId: String): Ticket
+ getActiveTicket(plate: String): Ticket
+ closeTicket(ticketId: String, exitTime: LocalDateTime): boolean
+ isVehicleParked(plate: String): boolean
+ getAllParkedVehicles(): List<Ticket>


BillingService
─────────────────────────────
- fineManager: FineManager
─────────────────────────────
+ calculateParkingFee(...): double
+ generateBill(...): Map<String, Object>
+ formatBill(bill: Map): String


FineManager  (Observer Subject + Strategy Context)
─────────────────────────────
- fineDAO: FineDAO
- strategies: Map<FineScheme, FineCalculationStrategy>
- currentStrategy: FineCalculationStrategy
- listeners: List<ParkingEventListener>
─────────────────────────────
+ setFineStrategy(scheme: FineScheme): void
+ detectAndGenerateFines(...): List<Fine>
+ getUnpaidFines(plate: String): List<Fine>
+ markFinesPaid(fineIds: List<Integer>): boolean
+ addListener(listener: ParkingEventListener): void


PaymentService  (Observer Subject)
─────────────────────────────
- paymentDAO: PaymentDAO
- fineManager: FineManager
- listeners: List<ParkingEventListener>
─────────────────────────────
+ processPayment(...): Payment
+ generateReceipt(...): String
+ getTotalRevenue(): double
+ addListener(listener: ParkingEventListener): void


ReservationService
─────────────────────────────
- reservationDAO: ReservationDAO
- parkingService: ParkingService
─────────────────────────────
+ createReservation(spotId: String): Reservation
+ hasActiveReservation(spotId: String): boolean
+ hasReservation(spotId: String, plate: String): boolean
+ useReservation(spotId: String, plate: String): boolean
```

---

## Controller Layer (MVC Pattern)

```java
EntryController
─────────────────────────────
- parkingService: ParkingService
- vehicleService: VehicleService
- ticketService: TicketService
- reservationService: ReservationService
- fineManager: FineManager
─────────────────────────────
+ findSuitableSpots(vehicleType: VehicleType): List<ParkingSpot>
+ parkVehicle(plate, vehicleType, spotId): Ticket


ExitController
─────────────────────────────
- parkingService: ParkingService
- vehicleService: VehicleService
- ticketService: TicketService
- billingService: BillingService
- paymentService: PaymentService
- fineManager: FineManager
─────────────────────────────
+ calculateBill(plate: String): Map<String, Object>
+ processExit(plate: String, method: PaymentMethod): Payment
+ getBillSummary(bill: Map): String
+ generateReceipt(payment, bill): String


AdminController
─────────────────────────────
- fineManager: FineManager
- parkingService: ParkingService
- paymentService: PaymentService
- reservationService: ReservationService
- configDAO: SystemConfigDAO
─────────────────────────────
+ changeFineScheme(scheme: FineScheme): boolean
+ getCurrentFineScheme(): FineScheme
+ getOccupancyStats(): Map<String, Object>
+ getRevenueStats(): Map<String, Object>
+ getFineStats(): Map<String, Object>
+ getSystemStats(): Map<String, Object>


ReportController
─────────────────────────────
- adminController: AdminController
─────────────────────────────
+ generateOccupancyReport(): String
+ generateRevenueReport(): String
+ generateFineReport(): String
+ generateCurrentlyParkedReport(): String
+ generateReservationReport(): String
+ generateSystemSummary(): String
```

---

## UI Layer (Swing GUI)

```java
MainFrame extends JFrame
─────────────────────────────
- tabbedPane: JTabbedPane
- entryPanel: EntryPanel
- exitPanel: ExitPanel
- adminPanel: AdminPanel
- reportPanel: ReportPanel
─────────────────────────────
+ MainFrame()
- initializeServices(): void
- createMenuBar(): void
- createTabbedPane(): void


EntryPanel extends JPanel
─────────────────────────────
- entryController: EntryController
- plateField: JTextField
- vehicleTypeCombo: JComboBox<VehicleType>
- spotsTable: JTable
─────────────────────────────
- searchAvailableSpots(): void
- parkVehicle(): void
+ refresh(): void


ExitPanel extends JPanel implements ParkingEventListener
─────────────────────────────
- exitController: ExitController
- plateField: JTextField
- billArea: JTextArea
- cashRadio: JRadioButton
- cardRadio: JRadioButton
─────────────────────────────
- calculateBill(): void
- processPayment(): void
+ onParkingEvent(...): void


AdminPanel extends JPanel implements ParkingEventListener
─────────────────────────────
- adminController: AdminController
- fineSchemeCombo: JComboBox<FineScheme>
- occupancyLabel: JLabel
- revenueLabel: JLabel
- finesLabel: JLabel
- parkedVehiclesTable: JTable
- unpaidFinesTable: JTable
─────────────────────────────
- changeFineScheme(): void
- updateStatistics(): void
+ refresh(): void
+ onParkingEvent(...): void  // Auto-refresh


ReportPanel extends JPanel implements ParkingEventListener
─────────────────────────────
- reportController: ReportController
- reportTypeCombo: JComboBox<String>
- reportArea: JTextArea
─────────────────────────────
- generateReport(): void
- printReport(): void
+ refresh(): void
+ onParkingEvent(...): void  // Auto-regenerate
```

---

## Utility Classes

```java
PlateValidator
─────────────────────────────
+ validateAndNormalize(plate: String): String
+ isValid(plate: String): boolean


TimeUtil
─────────────────────────────
+ now(): LocalDateTime
+ formatForDisplay(time: LocalDateTime): String
+ formatForDatabase(time: LocalDateTime): String
+ parseFromDatabase(timeStr: String): LocalDateTime
+ calculateDurationHours(entry, exit): long


TicketGenerator
─────────────────────────────
+ generateTicketId(plate: String): String
  // Format: T-PLATE-TIMESTAMP


Constants
─────────────────────────────
+ OVERSTAY_THRESHOLD_HOURS: int = 24
+ FIXED_FINE_AMOUNT: double = 50.0
+ PROGRESSIVE_TIER_1: double = 50.0
+ PROGRESSIVE_TIER_2: double = 150.0
+ PROGRESSIVE_TIER_3: double = 300.0
+ PROGRESSIVE_TIER_4: double = 500.0
+ HOURLY_FINE_RATE: double = 20.0
+ HANDICAPPED_RATE: double = 2.0
```

---

## Key Relationships

### Composition
- **ParkingLot** ◆─── **Floor** (1 to many)
- **Floor** ◆─── **ParkingSpot** (1 to many)

### Aggregation
- **FineManager** ◇─── **FineCalculationStrategy** (uses)
- **AdminPanel** ◇─── **AdminController** (uses)

### Association
- **Ticket** ─── **Vehicle** (references plate)
- **Ticket** ─── **ParkingSpot** (references spot)
- **Fine** ─── **Ticket** (references)
- **Payment** ─── **Ticket** (references)

### Inheritance
- **Vehicle** ▲─── Motorcycle, Car, SUV, HandicappedVehicle

### Implementation
- **ParkingEventListener** ◁── AdminPanel, ReportPanel, ExitPanel
- **FineCalculationStrategy** ◁── FixedFineStrategy, ProgressiveFineStrategy, HourlyFineStrategy

---

## Class Diagram Statistics

| Category | Count |
|----------|-------|
| **Classes** | 52 |
| **Interfaces** | 2 |
| **Enums** | 6 |
| **Abstract Classes** | 1 (Vehicle) |
| **Inheritance Hierarchies** | 1 (Vehicle) |
| **Pattern Implementations** | 6 |
| **Total Methods** | ~350 |
| **Total Attributes** | ~150 |

---

## Design Principles Applied

1. **Single Responsibility**: Each class has one clear purpose
2. **Open-Closed**: New strategies/observers can be added without modification
3. **Liskov Substitution**: Vehicle hierarchy is properly substitutable
4. **Interface Segregation**: Small, focused interfaces
5. **Dependency Inversion**: Controllers depend on abstractions
6. **DRY**: Code reuse through inheritance and composition
7. **SOLID**: All principles demonstrated

---

This class diagram demonstrates a well-structured, maintainable OOP system with clear separation of concerns and proper use of design patterns.
