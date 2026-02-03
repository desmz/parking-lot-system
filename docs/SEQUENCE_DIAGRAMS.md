# Sequence Diagrams

## Parking Lot Management System - Key Workflows

---

## 1. Vehicle Entry Workflow

```
Actor: Driver
Components: EntryPanel → EntryController → VehicleService → TicketService → 
            ParkingService → ReservationService → Database

Driver          EntryPanel      EntryController    VehicleService    TicketService    ParkingService    ReservationService    Database
  │                 │                  │                  │                │                 │                    │              │
  │  Enter plate    │                  │                  │                │                 │                    │              │
  │  "ABC1234"      │                  │                  │                │                 │                    │              │
  │────────────────>│                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │  Select type    │                  │                  │                │                 │                    │              │
  │  "CAR"          │                  │                  │                │                 │                    │              │
  │────────────────>│                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │  Click "Search" │                  │                  │                │                 │                    │              │
  │────────────────>│                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │  findSuitableSpots(CAR)             │                │                 │                    │              │
  │                 │─────────────────>│                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  getSuitableSpots(CAR)            │                 │                    │              │
  │                 │                  │───────────────────────────────────>│                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │  Query spots    │                    │              │
  │                 │                  │                  │                │────────────────────────────────────────────────────>│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │  [COMPACT & REGULAR spots available]                │
  │                 │                  │                  │                │<────────────────────────────────────────────────────│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [List of spots] │                │                 │                    │              │
  │                 │                  │<───────────────────────────────────│                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │  [Display spots] │                  │                │                 │                    │              │
  │                 │<─────────────────│                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │  Select spot    │                  │                  │                │                 │                    │              │
  │  "F1-R1-S5"     │                  │                  │                │                 │                    │              │
  │────────────────>│                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │  Click "Park"   │                  │                  │                │                 │                    │              │
  │────────────────>│                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │  parkVehicle("ABC1234", CAR, "F1-R1-S5")            │                 │                    │              │
  │                 │─────────────────>│                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Validate plate]│                │                 │                    │              │
  │                 │                  │  PlateValidator  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  registerVehicle("ABC1234", CAR) │                 │                    │              │
  │                 │                  │─────────────────>│                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │  Check if exists                │                    │              │
  │                 │                  │                  │────────────────────────────────────────────────────────>│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │  [Vehicle exists/created]       │                    │              │
  │                 │                  │                  │<────────────────────────────────────────────────────────│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Vehicle object]│                │                 │                    │              │
  │                 │                  │<─────────────────│                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Check if already parked]        │                 │                    │              │
  │                 │                  │───────────────────────────────────>│                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Not parked]    │                │                 │                    │              │
  │                 │                  │<───────────────────────────────────│                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [If spot is RESERVED]            │                 │                    │              │
  │                 │                  │───────────────────────────────────────────────────────────────────────>│              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  hasReservation("F1-R1-S5", "ABC1234")             │                    │              │
  │                 │                  │───────────────────────────────────────────────────────────────────────>│              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │  [Check reservation]             │
  │                 │                  │                  │                │                 │                    │────────────>│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [true/false]    │                │                 │                    │<────────────│
  │                 │                  │<───────────────────────────────────────────────────────────────────────│              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  allocateSpot("F1-R1-S5", "ABC1234")                │                    │              │
  │                 │                  │───────────────────────────────────────────────────>│                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │  UPDATE spot SET   │              │
  │                 │                  │                  │                │                 │  occupied=true     │              │
  │                 │                  │                  │                │                 │────────────────────────────────>│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │  [Success]         │              │
  │                 │                  │                  │                │                 │<────────────────────────────────│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Allocated]     │                │                 │                    │              │
  │                 │                  │<───────────────────────────────────────────────────│                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  createTicket("ABC1234", "F1-R1-S5")                │                    │              │
  │                 │                  │───────────────────────────────────>│                │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │  [Generate ticket ID]            │                    │              │
  │                 │                  │                  │  [Get current time]              │                    │              │
  │                 │                  │                  │  [Lock fine scheme from config]  │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │  INSERT ticket │                 │                    │              │
  │                 │                  │                  │────────────────────────────────────────────────────────>│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │                  │  [Ticket created]                │                    │              │
  │                 │                  │                  │<────────────────────────────────────────────────────────│
  │                 │                  │                  │                │                 │                    │              │
  │                 │                  │  [Ticket object] │                │                 │                    │              │
  │                 │                  │<───────────────────────────────────│                │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │                 │  [Success + Ticket details]         │                │                 │                    │              │
  │                 │<─────────────────│                  │                │                 │                    │              │
  │                 │                  │                  │                │                 │                    │              │
  │  [Show success  │                  │                  │                │                 │                    │              │
  │   message with  │                  │                  │                │                 │                    │              │
  │   ticket info]  │                  │                  │                │                 │                    │              │
  │<────────────────│                  │                  │                │                 │                    │              │
```

**Key Points**:
1. Plate validation happens first
2. Vehicle auto-registered if not exists
3. Double-parking check prevents duplicate entry
4. Reservation validated for RESERVED spots
5. Spot allocated BEFORE ticket creation
6. If ticket creation fails, spot is released (rollback)
7. Fine scheme is LOCKED when ticket created

---

## 2. Vehicle Exit & Payment Workflow

```
Actor: Driver
Components: ExitPanel → ExitController → TicketService → BillingService → 
            FineManager (Strategy Pattern) → PaymentService (Observer Pattern) → Database

Driver          ExitPanel       ExitController    TicketService    BillingService    FineManager    PaymentService    AdminPanel    Database
  │                 │                  │                │                │                 │                 │                │          │
  │  Enter plate    │                  │                │                │                 │                 │                │          │
  │  "ABC1234"      │                  │                │                │                 │                 │                │          │
  │────────────────>│                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │  Click          │                  │                │                │                 │                 │                │          │
  │  "Calculate"    │                  │                │                │                 │                 │                │          │
  │────────────────>│                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │  calculateBill("ABC1234")         │                │                 │                 │                │          │
  │                 │─────────────────>│                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  getActiveTicket("ABC1234")     │                 │                 │                │          │
  │                 │                  │───────────────>│                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │  SELECT * FROM tickets           │                 │                │          │
  │                 │                  │                │  WHERE plate='ABC1234'           │                 │                │          │
  │                 │                  │                │  AND exit_time IS NULL           │                 │                │          │
  │                 │                  │                │──────────────────────────────────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │  [Ticket with LOCKED fine scheme]│                 │                │          │
  │                 │                  │                │<──────────────────────────────────────────────────────────────────────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  [Ticket]      │                │                 │                 │                │          │
  │                 │                  │<───────────────│                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  generateBill(ticket, vehicle, spot, exitTime)    │                 │                │          │
  │                 │                  │────────────────────────────────>│                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  [Calculate duration]             │                │          │
  │                 │                  │                │                │  hoursParked = ceiling(exitTime - entryTime)        │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  [Calculate parking fee]          │                │          │
  │                 │                  │                │                │  parkingFee = hoursParked * vehicle.getParkingRate(spot)      │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  detectAndGenerateFines(ticket, spot, hoursParked) │          │
  │                 │                  │                │                │─────────────────>│                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  [Get strategy from ticket's locked scheme]    │
  │                 │                  │                │                │                 │  FineScheme ticketScheme = ticket.getFineScheme()
  │                 │                  │                │                │                 │  FineCalculationStrategy strategy = strategies.get(ticketScheme)
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  [Strategy Pattern: Calculate fine]            │
  │                 │                  │                │                │                 │  fineAmount = strategy.calculateFine(hoursParked, OVERSTAY)
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  [If fine > 0, create Fine object]             │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  INSERT fine    │                │          │
  │                 │                  │                │                │                 │──────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  [Fine saved]   │                │          │
  │                 │                  │                │                │                 │<──────────────────────────────────────────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  notifyListeners(FINE_GENERATED, fine)         │
  │                 │                  │                │                │                 │────────────────────────────────>│          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  onParkingEvent(FINE_GENERATED)
  │                 │                  │                │                │                 │                 │                │<─────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  [AdminPanel   │          │
  │                 │                  │                │                │                 │                 │   auto-refreshes         │
  │                 │                  │                │                │                 │                 │   fine stats]  │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  [List of new fines]              │                │          │
  │                 │                  │                │                │<─────────────────│                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  getUnpaidFines("ABC1234")        │                │          │
  │                 │                  │                │                │─────────────────>│                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  SELECT * FROM fines              │          │
  │                 │                  │                │                │                 │  WHERE plate='ABC1234'            │          │
  │                 │                  │                │                │                 │  AND is_paid=0                    │          │
  │                 │                  │                │                │                 │──────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  [Previous unpaid fines]          │          │
  │                 │                  │                │                │                 │<──────────────────────────────────────────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  [List of unpaid fines]           │                │          │
  │                 │                  │                │                │<─────────────────│                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │  [Calculate totals]               │                │          │
  │                 │                  │                │                │  totalDue = parkingFee + newFines + unpaidFines               │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  [Bill Map]    │                │                 │                 │                │          │
  │                 │                  │<────────────────────────────────│                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │  [Display bill]  │                │                │                 │                 │                │          │
  │                 │<─────────────────│                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │  [Review bill]  │                  │                │                │                 │                 │                │          │
  │  Select CASH    │                  │                │                │                 │                 │                │          │
  │────────────────>│                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │  Click          │                  │                │                │                 │                 │                │          │
  │  "Process"      │                  │                │                │                 │                 │                │          │
  │────────────────>│                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │  processExit("ABC1234", CASH)     │                │                 │                 │                │          │
  │                 │─────────────────>│                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  processPayment(ticketId, plate, parkingFee, fineAmount, CASH)        │                │          │
  │                 │                  │───────────────────────────────────────────────────────────────────>│                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  INSERT payment│          │
  │                 │                  │                │                │                 │                 │──────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  [Payment saved]         │
  │                 │                  │                │                │                 │                 │<──────────────────────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  markAllFinesPaid(plate)          │          │
  │                 │                  │                │                │                 │<─────────────────│                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │  UPDATE fines   │                │          │
  │                 │                  │                │                │                 │  SET is_paid=1  │                │          │
  │                 │                  │                │                │                 │──────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  notifyListeners(PAYMENT_PROCESSED)
  │                 │                  │                │                │                 │                 │────────────────>│          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  onParkingEvent(PAYMENT_PROCESSED)
  │                 │                  │                │                │                 │                 │                │<─────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  [Observer Pattern:      │
  │                 │                  │                │                │                 │                 │   AdminPanel            │
  │                 │                  │                │                │                 │                 │   auto-refreshes        │
  │                 │                  │                │                │                 │                 │   revenue stats]        │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │  [Payment object]        │
  │                 │                  │                │                │                 │                 │<─────────────────────────│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  closeTicket(ticketId, exitTime)│                 │                 │                │          │
  │                 │                  │───────────────>│                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │  UPDATE tickets SET exit_time    │                 │                │          │
  │                 │                  │                │──────────────────────────────────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │  releaseSpot(spotId)            │                 │                 │                │          │
  │                 │                  │───────────────────────────────────────────────────────────────────────────────────────────────>│
  │                 │                  │                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │                 │  [Success +      │                │                │                 │                 │                │          │
  │                 │   Receipt]       │                │                │                 │                 │                │          │
  │                 │<─────────────────│                │                │                 │                 │                │          │
  │                 │                  │                │                │                 │                 │                │          │
  │  [Show receipt] │                  │                │                │                 │                 │                │          │
  │<────────────────│                  │                │                │                 │                 │                │          │
```

**Key Points**:
1. Bill calculation fetches ticket with LOCKED fine scheme
2. **Strategy Pattern**: Fine calculated using ticket's scheme, not current system scheme
3. **Observer Pattern**: Payment event notifies AdminPanel → auto-refresh
4. Duration uses ceiling rounding (Math.ceil)
5. Unpaid fines from previous visits are included
6. All fines marked as paid in one transaction
7. Ticket closed and spot released after successful payment

---

## 3. Observer Pattern - Real-Time Update Workflow

```
Scenario: Payment processed triggers AdminPanel auto-refresh

User            ExitPanel       PaymentService    FineManager    AdminPanel    ReportPanel    Database
  │                  │                  │                │              │              │          │
  │  [Process        │                  │                │              │              │          │
  │   Payment]       │                  │                │              │              │          │
  │─────────────────>│                  │                │              │              │          │
  │                  │                  │                │              │              │          │
  │                  │  processPayment()│                │              │              │          │
  │                  │─────────────────>│                │              │              │          │
  │                  │                  │                │              │              │          │
  │                  │                  │  INSERT payment│              │              │          │
  │                  │                  │───────────────────────────────────────────────────────>│
  │                  │                  │                │              │              │          │
  │                  │                  │  [Payment saved]              │              │          │
  │                  │                  │<───────────────────────────────────────────────────────│
  │                  │                  │                │              │              │          │
  │                  │                  │  markFinesPaid()              │              │          │
  │                  │                  │─────────────────>│              │              │          │
  │                  │                  │                │              │              │          │
  │                  │                  │                │  UPDATE fines│              │          │
  │                  │                  │                │───────────────────────────────────────>│
  │                  │                  │                │              │              │          │
  │                  │                  │  notifyListeners(PAYMENT_PROCESSED, payment)            │
  │                  │                  │───────────────────────────────>│              │          │
  │                  │                  │                │              │              │          │
  │                  │                  │                │  onParkingEvent(PAYMENT_PROCESSED, payment)
  │                  │                  │                │              │<─────────────│          │
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │  SwingUtilities.invokeLater(() -> {
  │                  │                  │                │              │    refresh();
  │                  │                  │                │              │  });         │          │
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │  getRevenueStats()      │
  │                  │                  │                │              │───────────────────────>│
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │  SELECT SUM(total_amount)
  │                  │                  │                │              │  FROM payments│          │
  │                  │                  │                │              │<───────────────────────│
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │  [Update UI] │          │
  │                  │                  │                │              │  revenueLabel.setText("RM " + total)
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │              │  onParkingEvent(PAYMENT_PROCESSED)
  │                  │                  │                │              │              │<─────────│
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │              │  SwingUtilities.invokeLater(() -> {
  │                  │                  │                │              │              │    refresh();
  │                  │                  │                │              │              │  });
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │              │  [If report displayed,
  │                  │                  │                │              │              │   regenerate it]
  │                  │                  │                │              │              │          │
  │                  │                  │                │              │              │  generateRevenueReport()
  │                  │                  │                │              │              │          │
  │  [UI shows       │                  │                │              │  [Revenue    │  [Report │
  │   updated        │                  │                │              │   stats      │   auto-  │
  │   receipt]       │                  │                │              │   updated]   │   updated]
```

**Key Points**:
1. Single event triggers multiple observers
2. **Thread Safety**: SwingUtilities.invokeLater() ensures UI updates on EDT
3. Each observer handles event independently
4. No tight coupling between subjects and observers
5. Easy to add new observers (extensibility)

---

## 4. Strategy Pattern - Fine Calculation Workflow

```
Scenario: Calculate fine using ticket's locked scheme (not current system scheme)

ExitController    BillingService    FineManager    Ticket    FineCalculationStrategy    Database
      │                  │                │            │              │                      │
      │  generateBill()  │                │            │              │                      │
      │─────────────────>│                │            │              │                      │
      │                  │                │            │              │                      │
      │                  │  ticket.getFineScheme()     │              │                      │
      │                  │────────────────────────────>│              │                      │
      │                  │                │            │              │                      │
      │                  │  [Returns FIXED]            │              │                      │
      │                  │  (scheme locked at entry)   │              │                      │
      │                  │<────────────────────────────│              │                      │
      │                  │                │            │              │                      │
      │                  │  detectAndGenerateFines(ticket, spot, 30h) │                      │
      │                  │─────────────────>│            │              │                      │
      │                  │                │            │              │                      │
      │                  │                │  ticketScheme = ticket.getFineScheme()            │
      │                  │                │  // Returns FIXED (locked)                        │
      │                  │                │            │              │                      │
      │                  │                │  strategy = strategies.get(ticketScheme)          │
      │                  │                │  // Gets FixedFineStrategy                        │
      │                  │                │            │              │                      │
      │                  │                │  strategy.calculateFine(30, OVERSTAY)             │
      │                  │                │───────────────────────────────────────────────>│  │
      │                  │                │            │              │                      │
      │                  │                │            │              │  // FixedFineStrategy logic:
      │                  │                │            │              │  if (hours > 24) return 50.0
      │                  │                │            │              │                      │
      │                  │                │  [Returns RM 50.00]       │                      │
      │                  │                │<───────────────────────────────────────────────│  │
      │                  │                │            │              │                      │
      │                  │                │  [Create Fine object]     │                      │
      │                  │                │  fine = new Fine(plate, ticketId, OVERSTAY, 50.0, FIXED, now())
      │                  │                │            │              │                      │
      │                  │                │  INSERT INTO fines                               │
      │                  │                │─────────────────────────────────────────────────────>│
      │                  │                │            │              │                      │
      │                  │  [Fine: RM 50]  │            │              │                      │
      │                  │<─────────────────│            │              │                      │


IMPORTANT: If system scheme changes to PROGRESSIVE while vehicle is parked:
  ✓ Vehicle STILL uses FIXED strategy (from ticket.getFineScheme())
  ✗ Vehicle does NOT use PROGRESSIVE (current system scheme is ignored)

This demonstrates IMMUTABILITY and TEMPORAL COUPLING.
```

**Key Points**:
1. Fine scheme retrieved from **ticket**, not from system config
2. **Strategy Pattern**: Different algorithm selected based on ticket's scheme
3. Easy to add new strategies without modifying FineManager
4. Each strategy implements same interface but different logic
5. Demonstrates **Open-Closed Principle**

---

## Sequence Diagram Summary

| Diagram | Primary Patterns | Key Components |
|---------|------------------|----------------|
| **Vehicle Entry** | DAO, Template Method | EntryController, Services, DAOs |
| **Vehicle Exit** | Strategy, Observer, DAO | ExitController, FineManager, PaymentService |
| **Observer Pattern** | Observer | PaymentService → AdminPanel, ReportPanel |
| **Strategy Pattern** | Strategy | FineManager, FineCalculationStrategy implementations |

---

These sequence diagrams demonstrate:
- ✅ Proper layered architecture (UI → Controller → Service → DAO → Database)
- ✅ Design pattern implementations (Observer, Strategy, DAO, MVC)
- ✅ Critical business logic (fine scheme locking, ceiling rounding)
- ✅ Real-time updates (Observer pattern notification flow)
- ✅ Thread safety (SwingUtilities.invokeLater for UI updates)
