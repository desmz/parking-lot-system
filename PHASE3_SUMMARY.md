# Phase 3: Vehicle & Ticket Management - Implementation Summary

## 📋 Completed Components

### New Files Created (7 files)

```
src/parkinglotmanagementsystem/
├── model/
│   └── Ticket.java                              [NEW] Parking ticket domain class
├── dao/
│   ├── VehicleDAO.java                          [NEW] Vehicle data access
│   ├── TicketDAO.java                           [NEW] Ticket data access
│   └── SystemConfigDAO.java                     [NEW] System configuration data access
├── service/
│   ├── VehicleService.java                      [NEW] Vehicle registration business logic
│   └── TicketService.java                       [NEW] Ticket management business logic
└── controller/
    ├── EntryController.java                     [NEW] Vehicle entry workflow
    └── ExitController.java                      [NEW] Vehicle exit workflow
```

### Updated Files
- **Main.java** - Updated with Phase 3 comprehensive tests

---

## 🎯 Features Implemented

### ✅ 1. Ticket Domain Model

**Class**: `Ticket.java`

**Fields**:
- `ticketId` - Format: T-PLATE-TIMESTAMP (e.g., T-ABC1234-1738412345678)
- `plateNumber` - Vehicle's plate number
- `spotId` - Parking spot ID
- `entryTime` - LocalDateTime when vehicle entered
- `exitTime` - LocalDateTime when vehicle exited (null if still parked)
- `fineScheme` - Fine scheme active at entry time (LOCKED)

**Key Methods**:
- `isActive()` - Returns true if vehicle still parked
- `hasExited()` - Returns true if vehicle has exited
- `recordExit(LocalDateTime)` - Records exit time

**Interview Points**:
- Fine scheme is **locked at entry time**
- Supports the requirement: "fine scheme change applies to future entries only"
- Immutable after creation (except exitTime)

---

### ✅ 2. Vehicle Data Access (VehicleDAO)

**Class**: `VehicleDAO.java`

**Methods**:
- `insertVehicle(Vehicle)` - Registers a new vehicle
- `findVehicleByPlate(String)` - Retrieves vehicle by plate number
- `vehicleExists(String)` - Checks if vehicle is registered
- `deleteVehicle(String)` - Removes a vehicle
- `getTotalVehicleCount()` - Returns count of registered vehicles

**Special Features**:
- Handles duplicate insertions gracefully (returns true if already exists)
- Polymorphic vehicle creation (creates correct subclass based on type)
- UNIQUE constraint on plate_number prevents duplicates

**Interview Defense**:
- **Q**: Why handle duplicate insertions?
- **A**: In real-world scenarios, same vehicle may enter multiple times. We register once, reuse thereafter.

---

### ✅ 3. Ticket Data Access (TicketDAO)

**Class**: `TicketDAO.java`

**Methods**:
- `insertTicket(Ticket)` - Creates new parking ticket
- `findActiveTicket(String plateNumber)` - Gets current active ticket for vehicle
- `findTicketById(String)` - Retrieves ticket by ID
- `updateExitTime(String ticketId, LocalDateTime)` - Records exit
- `getAllActiveTickets()` - Lists all currently parked vehicles
- `getTicketsByPlate(String)` - Gets parking history for a plate
- `isVehicleParked(String)` - Checks if vehicle currently parked

**Key Query**:
```sql
SELECT * FROM tickets 
WHERE plate_number = ? AND exit_time IS NULL
ORDER BY entry_time DESC LIMIT 1;
```
This finds the **active ticket** (exit_time IS NULL).

**Interview Defense**:
- **Q**: Why ORDER BY entry_time DESC?
- **A**: In case of database inconsistency, we want the most recent entry.

---

### ✅ 4. System Configuration (SystemConfigDAO)

**Class**: `SystemConfigDAO.java`

**Methods**:
- `setConfig(String key, String value)` - Sets configuration value
- `getConfig(String key)` - Retrieves configuration value
- `getCurrentFineScheme()` - Gets active fine scheme
- `setFineScheme(FineScheme)` - Changes fine scheme

**Key Feature**:
- Uses SQLite's **UPSERT** (INSERT ... ON CONFLICT DO UPDATE)
- Stores current fine scheme in system_config table
- Used by TicketService to lock fine scheme at ticket creation

**Interview Defense**:
- **Q**: Why store fine scheme in both system_config AND tickets?
- **A**: 
  - `system_config`: Current active scheme (can change)
  - `tickets.fine_scheme`: Scheme locked at entry time (immutable)
  - This implements "scheme change applies to future entries only"

---

### ✅ 5. Vehicle Service (VehicleService)

**Class**: `VehicleService.java`

**Methods**:
- `registerVehicle(String plate, VehicleType)` - Registers and creates Vehicle object
- `getVehicle(String plate)` - Retrieves vehicle
- `isVehicleRegistered(String)` - Checks registration
- `getTotalVehicleCount()` - Stats

**Workflow**:
```
User Input (plate, type)
    ↓
PlateValidator.validateAndNormalize()
    ↓
Check if already exists
    ↓ (if not)
Create correct Vehicle subclass
    ↓
VehicleDAO.insertVehicle()
    ↓
Return Vehicle object
```

**Polymorphic Vehicle Creation**:
```java
switch (vehicleType) {
    case MOTORCYCLE: return new Motorcycle(plate);
    case CAR: return new Car(plate);
    case SUV: return new SUV(plate);
    case HANDICAPPED: return new HandicappedVehicle(plate);
}
```

---

### ✅ 6. Ticket Service (TicketService)

**Class**: `TicketService.java`

**Methods**:
- `createTicket(String plate, String spot)` - Issues new ticket
- `getActiveTicket(String)` - Gets current ticket for vehicle
- `closeTicket(String ticketId, LocalDateTime)` - Records exit
- `getAllParkedVehicles()` - Lists active tickets
- `getTicketHistory(String)` - Gets all tickets for a plate
- `calculateDuration(Ticket)` - Calculates hours parked (ceiling)

**Ticket Creation Workflow**:
```
1. Check if vehicle already parked → reject if yes
2. Generate ticket ID (T-PLATE-TIMESTAMP)
3. Get current time as entry time
4. Get current fine scheme (LOCKS IT)
5. Create Ticket object
6. Save to database
7. Return ticket
```

**Duration Calculation**:
```java
long hours = TimeUtil.calculateDurationHours(entryTime, exitTime);
// Uses ceiling rounding: 2h 15min → 3 hours
```

**Interview Defense**:
- **Q**: Why lock fine scheme at ticket creation?
- **A**: Assignment requires "fine scheme change applies to future entries only". 
  - Vehicle entering now uses current scheme
  - If admin changes scheme later, this vehicle still uses original scheme
  - New vehicles use new scheme

---

### ✅ 7. Entry Controller (EntryController)

**Class**: `EntryController.java`

**Main Method**: `parkVehicle(String plate, VehicleType type, String spotId)`

**Complete Entry Workflow**:
```
1. Validate plate number (PlateValidator)
2. Register vehicle if not already registered (VehicleService)
3. Verify vehicle type matches registration
4. Check if vehicle already parked (TicketService)
5. Validate spot exists and is available (ParkingService)
6. Check vehicle-spot compatibility (Vehicle.canParkIn())
7. Allocate spot (ParkingService)
8. Create ticket (TicketService)
9. Return ticket (or rollback if ticket creation fails)
```

**Rollback on Failure**:
```java
if (ticket == null) {
    parkingService.releaseSpot(spotId);  // Rollback!
    return null;
}
```

**Error Handling**:
- Invalid plate format → throw exception
- Vehicle already parked → return null, log error
- Spot not available → return null, log error
- Type mismatch → return null, log error

**Interview Defense**:
- **Q**: Why rollback spot allocation if ticket creation fails?
- **A**: Maintains data consistency. If ticket isn't created, spot shouldn't be marked occupied.

---

### ✅ 8. Exit Controller (ExitController)

**Class**: `ExitController.java`

**Main Methods**:
1. `calculateBill(String plate)` - Returns billing details
2. `processExit(String plate)` - Processes vehicle exit
3. `getBillSummary(Map)` - Formats bill for display

**Bill Calculation Workflow**:
```
1. Find active ticket
2. Get vehicle object
3. Get parking spot
4. Calculate duration (entry → current time)
5. Get hourly rate (vehicle.getParkingRate(spot))
6. Calculate parking fee = hours × rate
7. [Phase 4: Add fine calculation]
8. Return Map with all details
```

**Handicapped Pricing Example**:
```java
// Handicapped vehicle in HANDICAPPED spot
vehicle.getParkingRate(spot) → 0.0 (FREE!)

// Handicapped vehicle in REGULAR spot
vehicle.getParkingRate(spot) → 2.0 (RM 2/hr)
```

**Exit Processing Workflow**:
```
1. Find active ticket
2. Close ticket (record exit time)
3. Release spot (mark as available)
4. Calculate duration
5. Display summary
```

**Interview Defense**:
- **Q**: Why separate calculateBill() and processExit()?
- **A**: 
  - `calculateBill()`: Preview bill before payment
  - `processExit()`: Actually process the exit
  - In Phase 4, payment happens between these two steps

---

## 🧪 Testing in Main.java

### Test 1: Vehicle Registration
- Registers 4 vehicles: CAR, MOTORCYCLE, SUV, HANDICAPPED
- Tests duplicate registration (should succeed without error)

### Test 2: Vehicle Entry (Complete Workflow)
- Parks CAR in COMPACT spot
- Parks MOTORCYCLE in COMPACT spot
- Parks SUV in REGULAR spot
- Parks HANDICAPPED vehicle in HANDICAPPED spot
- Verifies all parkings successful

### Test 3: Currently Parked Vehicles
- Lists all active tickets
- Displays plate, spot, entry time, fine scheme

### Test 4: Bill Calculation
- Calculates bill for parked vehicle
- Shows entry time, exit time, duration
- Shows hourly rate, parking fee
- Shows fine scheme (locked at entry)

### Test 5: Vehicle Exit
- Exits one vehicle
- Verifies spot released
- Tries to exit same vehicle again (should fail)

### Expected Output:
```
=============================================================
PARKING LOT MANAGEMENT SYSTEM - PHASE 3 TEST
=============================================================

...

Testing Vehicle Registration...

Registering: ABC1234 as CAR
Vehicle registered: Vehicle[Plate=ABC1234, Type=CAR]
  ✓ Success

...

=== VEHICLE ENTRY SUCCESSFUL ===
Plate: ABC1234
Spot: F1-R1-S4
Ticket: T-ABC1234-1738412345678
Entry Time: 01-02-2026 11:30:00
Fine Scheme: FIXED

...

Currently Parked Vehicles: 4

Plate           Spot         Entry Time           Fine Scheme    
----------------------------------------------------------------------
ABC1234         F1-R1-S4     01-02-2026 11:30:00  FIXED
WXY9876         F1-R1-S1     01-02-2026 11:30:01  FIXED
...

=== PARKING BILL ===
Ticket ID: T-ABC1234-1738412345678
Plate Number: ABC1234
Spot: F1-R1-S4

Entry Time: 01-02-2026 11:30:00
Exit Time: 01-02-2026 11:30:05
Duration: 1 hours

Hourly Rate: RM 2.00/hr
Parking Fee: RM 2.00
Fine Amount: RM 0.00
-------------------
Total Due: RM 2.00

Fine Scheme: FIXED

...

=== VEHICLE EXIT SUCCESSFUL ===
Plate: ABC1234
Spot: F1-R1-S4
Entry Time: 01-02-2026 11:30:00
Exit Time: 01-02-2026 11:30:05
Duration: 1 hours

...

STATISTICS
Total Vehicles Registered: 4
Total Tickets Issued: 4
Currently Parked: 3
```

---

## 🎨 Design Patterns & Principles

### 1. Service Layer Pattern
- **EntryController, ExitController**: Orchestrate business logic
- **VehicleService, TicketService**: Encapsulate domain operations
- **Separation of Concerns**: Controllers don't access DAOs directly

### 2. Data Access Object (DAO) Pattern
- **VehicleDAO, TicketDAO, SystemConfigDAO**: Isolate database operations
- Easy to mock for unit testing
- Easy to switch databases

### 3. Transaction Management (Basic)
- Rollback in EntryController if ticket creation fails
- Demonstrates atomicity concept

### 4. Polymorphism
- `Vehicle.getParkingRate(spot)` - Different behavior per subclass
- `HandicappedVehicle` overrides to provide special pricing

### 5. Encapsulation
- Services hide complexity from controllers
- DAOs hide SQL from services
- Each layer has clear responsibilities

---

## 📊 Database Interactions

### Ticket Creation:
```sql
INSERT INTO tickets 
(ticket_id, plate_number, spot_id, entry_time, exit_time, fine_scheme)
VALUES (?, ?, ?, ?, NULL, ?);
```

### Find Active Ticket:
```sql
SELECT * FROM tickets 
WHERE plate_number = ? AND exit_time IS NULL
ORDER BY entry_time DESC LIMIT 1;
```

### Update Exit Time:
```sql
UPDATE tickets 
SET exit_time = ? 
WHERE ticket_id = ?;
```

### Vehicle Registration:
```sql
INSERT INTO vehicles 
(plate_number, vehicle_type) 
VALUES (?, ?);
```

---

## ✅ Interview Defense Points

### Q: How does the system prevent double parking?
**A**: 
1. `TicketService.createTicket()` checks `isVehicleParked(plate)`
2. This queries: `SELECT * FROM tickets WHERE plate_number = ? AND exit_time IS NULL`
3. If active ticket exists, reject new entry
4. Ensures one vehicle = one active ticket at a time

### Q: How does fine scheme locking work?
**A**:
1. When vehicle enters, `TicketService` reads `system_config.FINE_SCHEME`
2. Stores this value in `tickets.fine_scheme`
3. If admin later changes `system_config`, this ticket retains original scheme
4. Billing uses `ticket.getFineScheme()`, not current system scheme
5. This implements "future entries only" requirement

### Q: Why use controllers AND services?
**A**:
- **Controllers**: Workflow orchestration, user-facing operations
- **Services**: Business logic, domain operations
- **Separation**: Controllers can be replaced (e.g., Swing UI, REST API) without changing services
- **Testability**: Services can be tested independently

### Q: How would you add reservation validation?
**A** (Preview of future enhancement):
```java
// In EntryController.parkVehicle():
if (spot.getSpotType() == SpotType.RESERVED) {
    if (!reservationService.hasReservation(spotId, plateNumber)) {
        // Generate fine for reserved spot misuse
        return null;
    }
}
```

### Q: How does ceiling rounding work?
**A**:
```java
long seconds = duration.getSeconds();
long hours = (seconds + 3599) / 3600;

// Examples:
// 1 second → (1 + 3599) / 3600 = 1 hour
// 3600 seconds (1h) → (3600 + 3599) / 3600 = 2 hours
// 3601 seconds (1h 1s) → (3601 + 3599) / 3600 = 2 hours
// 7200 seconds (2h) → (7200 + 3599) / 3600 = 3 hours
```

---

## 🚀 Phase 3 Statistics

- **New Files Created**: 7
- **Updated Files**: 1
- **New Classes**: 7
- **New Methods**: ~40
- **Lines of Code Added**: ~1,200
- **Total LOC (Phase 1-3)**: ~3,700

---

## 📝 Next Phase Preview

### Phase 4: Billing, Fine & Payment Processing

**Will implement**:
1. **Fine Calculation Strategies** (Observer/Composite Pattern)
   - FixedFineStrategy
   - ProgressiveFineStrategy
   - HourlyFineStrategy

2. **Fine domain class**

3. **Payment domain class**

4. **FineDAO, PaymentDAO**

5. **BillingService**
   - Complete parking fee calculation
   - Fine detection (overstay, reserved misuse)
   - Fine calculation using strategies

6. **PaymentService**
   - Process cash/card payments
   - Generate receipts
   - Mark fines as paid

7. **Update ExitController**
   - Integrate fine calculation
   - Process payments
   - Generate complete bill

---

## ✅ Phase 3 Completion Checklist

- [x] Ticket domain class implemented
- [x] VehicleDAO with CRUD operations
- [x] TicketDAO with active ticket queries
- [x] SystemConfigDAO for fine scheme management
- [x] VehicleService for registration
- [x] TicketService for ticket lifecycle
- [x] EntryController with complete entry workflow
- [x] ExitController with bill calculation
- [x] Fine scheme locking mechanism
- [x] Duration calculation (ceiling rounding)
- [x] Handicapped pricing logic
- [x] Comprehensive testing in Main.java
- [x] All code compiles without errors
- [x] Tests demonstrate all features

---

**Phase 3 Status**: ✅ **COMPLETED AND TESTED**

**Ready for**: Phase 4 - Billing, Fine & Payment Processing
