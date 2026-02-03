# Use Case Diagram

## Parking Lot Management System - Use Cases

### Actors

1. **Driver** (Primary Actor)
   - Uses the system to park and exit vehicles
   - Pays for parking and fines

2. **Admin** (Primary Actor)
   - Manages system configuration
   - Views reports and statistics
   - Manages reservations

3. **System** (Secondary Actor)
   - Database
   - Observer notifications

---

## Use Cases

### Driver Use Cases

**UC-1: Park Vehicle**
- **Actor**: Driver
- **Precondition**: Available parking spot exists
- **Main Flow**:
  1. Driver enters plate number and vehicle type
  2. System searches for suitable spots
  3. Driver selects a spot
  4. System validates compatibility
  5. System allocates spot
  6. System generates ticket with locked fine scheme
  7. System displays ticket details
- **Postcondition**: Vehicle is parked, ticket created
- **Alternate Flows**:
  - A1: No spots available → Display error
  - A2: Vehicle already parked → Reject request
  - A3: Reserved spot without reservation → Deny entry

**UC-2: Exit and Pay**
- **Actor**: Driver
- **Precondition**: Vehicle is currently parked
- **Main Flow**:
  1. Driver enters plate number
  2. System retrieves active ticket
  3. System calculates duration (ceiling rounded)
  4. System calculates parking fee
  5. System checks for overstay fines
  6. System retrieves unpaid fines from previous visits
  7. System displays complete bill
  8. Driver selects payment method
  9. System processes payment
  10. System marks fines as paid
  11. System closes ticket
  12. System releases parking spot
  13. System displays receipt
- **Postcondition**: Payment processed, vehicle exited
- **Alternate Flows**:
  - A1: Vehicle not found → Display error
  - A2: Payment fails → Retry

---

### Admin Use Cases

**UC-3: Change Fine Scheme**
- **Actor**: Admin
- **Precondition**: Admin is logged in
- **Main Flow**:
  1. Admin views current fine scheme
  2. Admin selects new scheme (FIXED/PROGRESSIVE/HOURLY)
  3. System confirms change affects future entries only
  4. Admin confirms
  5. System updates system_config
  6. System updates FineManager strategy
  7. System displays success message
- **Postcondition**: Fine scheme changed for new entries
- **Note**: Existing parked vehicles retain their scheme

**UC-4: View System Statistics**
- **Actor**: Admin
- **Main Flow**:
  1. Admin opens admin panel
  2. System displays real-time statistics:
     - Occupancy rate
     - Total revenue
     - Unpaid fines
  3. System shows currently parked vehicles
  4. System shows unpaid fines list
- **Postcondition**: Admin views current system state
- **Observer Pattern**: Stats auto-update on events

**UC-5: Generate Reports**
- **Actor**: Admin
- **Main Flow**:
  1. Admin selects report type
  2. System generates selected report:
     - System Summary
     - Occupancy Report
     - Revenue Report
     - Fine Report
     - Currently Parked Vehicles
     - Reservations Report
  3. System displays report
  4. Admin optionally prints report
- **Postcondition**: Report generated and displayed
- **Observer Pattern**: Reports auto-regenerate on data changes

**UC-6: Manage Reservations**
- **Actor**: Admin
- **Main Flow**:
  1. Admin selects RESERVED spot
  2. System creates reservation
  3. System marks spot as reserved
  4. Admin optionally assigns to plate number
- **Postcondition**: Reservation created
- **Alternate Flows**:
  - A1: Cancel reservation → Mark as inactive

---

## Use Case Relationships

### Include Relationships

- **Park Vehicle** includes **Validate Plate**
- **Park Vehicle** includes **Check Availability**
- **Exit and Pay** includes **Calculate Bill**
- **Exit and Pay** includes **Process Payment**
- **Calculate Bill** includes **Detect Fines**
- **Detect Fines** includes **Apply Fine Strategy**

### Extend Relationships

- **Generate Fine** extends **Park Vehicle** (when overstay detected at entry)
- **Show Unpaid Fines** extends **Calculate Bill** (when previous fines exist)
- **Auto-Refresh Stats** extends **View System Statistics** (Observer pattern)

---

## Use Case Diagram (Text Representation)

```
┌─────────────────────────────────────────────────────────────┐
│                  PARKING LOT MANAGEMENT SYSTEM               │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  DRIVER                    SYSTEM                   ADMIN    │
│    │                                                  │      │
│    │                                                  │      │
│    ├──► UC-1: Park Vehicle                          │      │
│    │         │                                        │      │
│    │         ├─[include]─► Validate Plate           │      │
│    │         ├─[include]─► Check Availability       │      │
│    │         └─[extend]──► Generate Fine (overstay) │      │
│    │                                                  │      │
│    ├──► UC-2: Exit and Pay                          │      │
│    │         │                                        │      │
│    │         ├─[include]─► Calculate Bill           │      │
│    │         │               │                        │      │
│    │         │               ├─[include]─► Detect Fines    │
│    │         │               │               │              │
│    │         │               │               └─► Apply Strategy
│    │         │               │                              │
│    │         │               └─[extend]──► Show Unpaid Fines
│    │         │                                        │      │
│    │         └─[include]─► Process Payment          │      │
│    │                                                  │      │
│    │                                                  │      │
│    │                                                  ├───► UC-3: Change Fine Scheme
│    │                                                  │      │
│    │                                                  ├───► UC-4: View Statistics
│    │                                                  │      │    [Observer: Auto-refresh]
│    │                                                  │      │
│    │                                                  ├───► UC-5: Generate Reports
│    │                                                  │      │    [Observer: Auto-regenerate]
│    │                                                  │      │
│    │                                                  └───► UC-6: Manage Reservations
│                                                              │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## Use Case Priorities

| Priority | Use Case | Reason |
|----------|----------|--------|
| HIGH | Park Vehicle | Core functionality |
| HIGH | Exit and Pay | Core functionality |
| HIGH | Calculate Bill | Required for exit |
| MEDIUM | Change Fine Scheme | Admin configuration |
| MEDIUM | View Statistics | Monitoring |
| MEDIUM | Generate Reports | Analysis |
| LOW | Manage Reservations | Optional feature |

---

## Traceability Matrix

| Use Case | Requirements | Design Patterns |
|----------|--------------|-----------------|
| UC-1 | Vehicle entry, spot allocation, ticket generation | DAO, Template Method |
| UC-2 | Billing, payment, fine accumulation | Strategy, DAO |
| UC-3 | Fine scheme management, temporal coupling | Strategy |
| UC-4 | Real-time statistics | Observer, DAO |
| UC-5 | Comprehensive reporting | Observer, DAO |
| UC-6 | Reservation system | DAO |

---

## Non-Functional Requirements

1. **Performance**: System should handle 200 spots efficiently
2. **Usability**: GUI must be intuitive for drivers
3. **Reliability**: Data must persist across restarts
4. **Maintainability**: Design patterns for extensibility
5. **Accuracy**: Ceiling rounding for duration calculation
6. **Immutability**: Fine scheme locked at ticket creation

---

## Actor Goals

### Driver Goals
- Park vehicle quickly
- Understand parking charges
- Pay and exit efficiently

### Admin Goals
- Monitor system health
- Generate accurate reports
- Configure system policies
- Manage special cases (reservations)

### System Goals
- Maintain data integrity
- Provide real-time updates
- Ensure accurate billing
- Enforce business rules
