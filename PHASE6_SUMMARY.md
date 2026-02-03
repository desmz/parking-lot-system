# Phase 6: Java Swing GUI Development - Implementation Summary

## 📋 Completed Components

### New Files Created (5 files)

```
src/parkinglotmanagementsystem/ui/
├── MainFrame.java                 [NEW] Main application window with tabs
├── EntryPanel.java                [NEW] Vehicle entry interface
├── ExitPanel.java                 [NEW] Vehicle exit & payment interface
├── AdminPanel.java                [NEW] Admin control panel (Observer pattern)
└── ReportPanel.java               [NEW] Reporting interface (Observer pattern)
```

### Updated Files (2 files)
- **Main.java** - Added GUI launcher with mode selection
- **build.xml** - Added `run-gui` target

---

## 🎯 Key Features Implemented

### ✅ 1. MainFrame - Application Container

**Features:**
- Tabbed interface with 4 panels
- Menu bar (File, Help)
- Status bar
- Observer pattern setup
- About dialog
- Refresh all panels functionality

**Initialization Sequence:**
```java
1. Initialize all services (ParkingService, FineManager, etc.)
2. Initialize all controllers
3. Create all panels
4. Setup Observer connections
5. Display frame
```

**Observer Setup:**
```java
fineManager.addListener(adminPanel);
fineManager.addListener(reportPanel);
paymentService.addListener(adminPanel);
paymentService.addListener(reportPanel);
paymentService.addListener(exitPanel);
```

---

### ✅ 2. EntryPanel - Vehicle Entry Interface

**Features:**
- Plate number input with validation
- Vehicle type selection
- Search available spots button
- Spots table display
- Park vehicle button
- Real-time form validation

**Workflow:**
```
1. User enters plate (e.g., ABC1234)
2. User selects vehicle type (CAR, MOTORCYCLE, etc.)
3. Click "Search Available Spots"
   └─> Displays table of suitable spots
4. User selects a spot from table
5. Click "Park Vehicle"
   └─> Validates → Parks → Shows ticket details
```

**Validation:**
- Plate format (3 letters + 4 digits)
- Spot selection required
- Duplicate parking prevention
- Vehicle-spot compatibility

**Success Output:**
```
=== VEHICLE PARKED SUCCESSFULLY ===

Ticket ID: T-ABC1234-1738415234567
Plate Number: ABC1234
Vehicle Type: CAR
Spot: F1-R1-S5
Entry Time: 01-02-2026 12:30:45
Fine Scheme: FIXED

Please keep your ticket for exit.
```

---

### ✅ 3. ExitPanel - Vehicle Exit & Payment

**Features:**
- Plate number input
- Calculate bill button
- Bill display with complete breakdown
- Payment method selection (Cash/Card)
- Process payment & exit button
- Receipt generation

**Workflow:**
```
1. User enters plate number
2. Click "Calculate Bill"
   └─> Displays complete bill with fines
3. Select payment method (Cash or Card)
4. Click "Process Payment & Exit"
   └─> Confirms → Processes → Shows receipt
```

**Bill Display:**
```
==================================================
PARKING BILL
==================================================
Ticket ID: T-ABC1234-1738415234567
Plate Number: ABC1234
Vehicle Type: CAR
Spot: F1-R1-S5 (COMPACT)

Entry Time: 01-02-2026 12:30:45
Exit Time: 01-02-2026 14:30:45
Duration: 2 hours

--------------------------------------------------
Hourly Rate: RM 2.00/hr
Parking Fee: RM 4.00

NEW FINES:
(if any)

UNPAID FINES FROM PREVIOUS VISITS:
(if any)

--------------------------------------------------
TOTAL DUE: RM 4.00
--------------------------------------------------
Fine Scheme (This Session): FIXED
==================================================
```

**Receipt Display:**
```
==================================================
PAYMENT RECEIPT
==================================================
Payment ID: 1
Ticket ID: T-ABC1234-1738415234567
Plate Number: ABC1234

Entry Time: 01-02-2026 12:30:45
Exit Time: 01-02-2026 14:30:45
Duration: 2 hours

--------------------------------------------------
Parking Fee: RM 4.00
Fine Amount: RM 0.00
--------------------------------------------------
Total Paid: RM 4.00
--------------------------------------------------
Payment Method: CASH
Payment Time: 01-02-2026 14:30:50

Thank you for using our parking facility!
==================================================
```

---

### ✅ 4. AdminPanel - System Administration (WITH OBSERVER PATTERN)

**Features:**
- Fine scheme management
- Real-time statistics (3 panels)
- Currently parked vehicles table
- Unpaid fines table
- **Auto-refresh on Observer events**

**Fine Scheme Management:**
```
Current Scheme: FIXED
Change to: [PROGRESSIVE ▼]
[Apply Scheme]

Confirmation Dialog:
"Change fine scheme from FIXED to PROGRESSIVE?

This will affect FUTURE vehicle entries only.
Existing parked vehicles will retain their current scheme."
```

**Real-Time Statistics (Observer Pattern):**
```
┌──────────────────────────────────────────────────────┐
│ Occupancy      │ Revenue        │ Unpaid Fines      │
│ 5 / 200 spots  │ RM 120.00      │ 2 fines           │
│ 2.5%           │ (15 trans)     │ RM 100.00         │
└──────────────────────────────────────────────────────┘
```

**Tables:**
1. **Currently Parked Vehicles**
   - Plate | Spot | Entry Time

2. **Unpaid Fines**
   - Plate | Type | Amount (RM)

**Observer Implementation:**
```java
@Override
public void onParkingEvent(ParkingEventType eventType, Object eventData) {
    SwingUtilities.invokeLater(() -> {
        switch (eventType) {
            case FINE_GENERATED:
            case FINE_PAID:
            case PAYMENT_PROCESSED:
            case REVENUE_UPDATED:
                refresh();  // Auto-refresh statistics and tables
                break;
        }
    });
}
```

**When Does It Auto-Refresh?**
- When a fine is generated → Updates fine stats
- When a payment is processed → Updates revenue stats
- When a fine is paid → Updates unpaid fines table

---

### ✅ 5. ReportPanel - Comprehensive Reporting (WITH OBSERVER PATTERN)

**Features:**
- Report type selection (6 types)
- Generate report button
- Large text area for report display
- Print report functionality
- **Auto-refresh on Observer events**

**Available Reports:**
1. System Summary
2. Occupancy Report
3. Revenue Report
4. Fine Report
5. Currently Parked Vehicles
6. Reservations Report

**Report Display:**
- Monospaced font for alignment
- Scrollable text area
- Print capability (Java print dialog)

**Observer Implementation:**
```java
@Override
public void onParkingEvent(ParkingEventType eventType, Object eventData) {
    SwingUtilities.invokeLater(() -> {
        // Auto-refresh if a report is currently displayed
        if (!reportArea.getText().isEmpty()) {
            refresh();  // Regenerate current report
        }
    });
}
```

**When Does It Auto-Refresh?**
- When a vehicle enters/exits → Occupancy report updates
- When payment is processed → Revenue report updates
- When fine is generated/paid → Fine report updates

---

## 🏗️ Observer Pattern Integration

### Architecture:

```
Subjects (Observable):
    FineManager
        └─> Notifies: FINE_GENERATED, FINE_PAID
    
    PaymentService
        └─> Notifies: PAYMENT_PROCESSED, REVENUE_UPDATED

Observers (Listeners):
    AdminPanel
        ├─> Listens to: FineManager
        ├─> Listens to: PaymentService
        └─> Action: Refresh statistics & tables
    
    ReportPanel
        ├─> Listens to: FineManager
        ├─> Listens to: PaymentService
        └─> Action: Regenerate current report
    
    ExitPanel
        ├─> Listens to: PaymentService
        └─> Action: (Placeholder for future enhancements)
```

### Event Flow Example:

```
User clicks "Process Payment" in ExitPanel
    ↓
ExitController.processExit() called
    ↓
PaymentService.processPayment() executed
    ↓
Payment saved to database
    ↓
PaymentService.notifyListeners(PAYMENT_PROCESSED, payment)
    ↓
    ├─> AdminPanel.onParkingEvent() triggered
    │     └─> SwingUtilities.invokeLater() → refresh()
    │           └─> Revenue stats update to RM 124.00
    │
    ├─> ReportPanel.onParkingEvent() triggered
    │     └─> SwingUtilities.invokeLater() → refresh()
    │           └─> Revenue report regenerates
    │
    └─> ExitPanel.onParkingEvent() triggered
          └─> (No action needed)
```

---

## 🎨 UI Design Principles

### Layout Strategy:

**MainFrame:**
- BorderLayout with tabbed pane in CENTER
- Menu bar at TOP
- Status bar at SOUTH

**EntryPanel:**
- BorderLayout:
  - NORTH: Input form (GridBagLayout)
  - CENTER: Spots table (JTable in JScrollPane)
  - SOUTH: Result area (JTextArea in JScrollPane)

**ExitPanel:**
- BorderLayout:
  - NORTH: Input form (FlowLayout)
  - CENTER: Bill display (JTextArea in JScrollPane)
  - SOUTH: Payment options (FlowLayout)

**AdminPanel:**
- BorderLayout:
  - NORTH: Fine scheme management
  - CENTER: GridLayout(2,1)
    - Top: Statistics (GridLayout(1,3))
    - Bottom: Tables (GridLayout(1,2))
  - SOUTH: Refresh button

**ReportPanel:**
- BorderLayout:
  - NORTH: Report selection (FlowLayout)
  - CENTER: Report display (JTextArea in JScrollPane)
  - SOUTH: Action buttons (FlowLayout)

### Color Scheme:
- Default system look and feel
- Titled borders for grouping
- Monospaced font for bills/receipts/reports

---

## 🚀 Running the Application

### Option 1: GUI Mode (Recommended)
```bash
ant run-gui
```

### Option 2: Console Test Mode
```bash
ant run
```

### Option 3: Interactive Mode (No arguments)
```bash
java -cp build:lib/sqlite-jdbc-3.45.0.0.jar parkinglotmanagementsystem.Main
```
Shows dialog:
```
┌─────────────────────────────────────────┐
│ Parking Lot Management System           │
│                                          │
│ Please select mode:                      │
│                                          │
│ [Launch GUI] [Run Tests] [Exit]         │
└─────────────────────────────────────────┘
```

---

## 📊 Phase 6 Statistics

- **New Classes**: 5 GUI classes
- **New Methods**: ~50
- **Lines Added**: ~1,500
- **Total LOC (Phase 1-6)**: ~8,700
- **Observer Connections**: 5 (2 subjects → 3 observers)
- **UI Components**: 40+ (buttons, fields, tables, etc.)

---

## 🎓 Interview Defense Points

### Q: Why use Observer Pattern for UI updates?
**A**:
- **Decoupling**: UI doesn't need to poll for changes
- **Real-time**: Updates happen immediately when events occur
- **Scalability**: Easy to add new observers (e.g., email notifications)
- **Thread-safe**: Uses SwingUtilities.invokeLater() for EDT

### Q: How does SwingUtilities.invokeLater() work?
**A**:
- Swing is single-threaded (Event Dispatch Thread)
- Observer events may come from background threads
- SwingUtilities.invokeLater() ensures UI updates happen on EDT
- Prevents ConcurrentModificationException and UI corruption

### Q: Why separate EntryController and EntryPanel?
**A**:
- **MVC Pattern**: Controller (business logic) separate from View (UI)
- **Testability**: Can test controller without UI
- **Reusability**: Same controller could work with different UIs (mobile, web)
- **Maintainability**: UI changes don't affect business logic

### Q: How would you add email notifications?
**A**:
```java
// Create EmailNotifier class
public class EmailNotifier implements ParkingEventListener {
    @Override
    public void onParkingEvent(ParkingEventType eventType, Object eventData) {
        if (eventType == ParkingEventType.PAYMENT_PROCESSED) {
            Payment payment = (Payment) eventData;
            sendReceiptEmail(payment);
        }
    }
}

// Register in MainFrame
EmailNotifier emailNotifier = new EmailNotifier();
paymentService.addListener(emailNotifier);
```
Zero changes to existing code!

### Q: Why use JTable instead of JList for spots?
**A**:
- **Multiple Columns**: Spot ID, Floor, Type, Rate, Status
- **Sorting**: Built-in column sorting
- **Selection**: Easy to detect which row is selected
- **Professional**: Better for tabular data

---

## 🐛 Error Handling in GUI

### Input Validation:
```java
// Plate validation
if (!PlateValidator.isValid(plate)) {
    JOptionPane.showMessageDialog(this,
        "Invalid plate number format!\n" +
        "Expected: 3 letters + 4 digits (e.g., ABC1234)",
        "Invalid Input",
        JOptionPane.ERROR_MESSAGE);
    return;
}
```

### Confirmation Dialogs:
```java
// Payment confirmation
int confirm = JOptionPane.showConfirmDialog(this,
    String.format("Confirm payment of RM %.2f via %s?", 
        totalDue, paymentMethod),
    "Confirm Payment",
    JOptionPane.YES_NO_OPTION);

if (confirm != JOptionPane.YES_OPTION) {
    return;  // User cancelled
}
```

### Success Messages:
```java
// Success notification
JOptionPane.showMessageDialog(this,
    "Vehicle parked successfully!\n" + 
    "Ticket: " + ticket.getTicketId(),
    "Success",
    JOptionPane.INFORMATION_MESSAGE);
```

---

## ✅ Phase 1-6 Complete Summary

| Phase | Status | Components |
|-------|--------|------------|
| **1-2** | ✅ DONE | Foundation, Database, Parking Structure |
| **3** | ✅ DONE | Vehicle & Ticket Management |
| **4** | ✅ DONE | Billing, Fines, Payment (Strategy & Observer) |
| **5** | ✅ DONE | Admin, Reporting, Reservations |
| **6** | ✅ DONE | Java Swing GUI with Observer Pattern |
| **7** | ⏳ NEXT | Integration & Testing |
| **8** | ⏳ TODO | Documentation & UML |

---

## 🚀 Next: Phase 7-8

**Phase 7**: Integration & Testing
- End-to-end scenarios
- Observer pattern verification
- GUI interaction testing
- Data persistence testing
- Edge case handling

**Phase 8**: Final Documentation
- UML diagrams (Use Case, Class, Sequence)
- README updates
- User manual
- Installation guide
- Final packaging

---

**Phase 6 is complete!** Full GUI with Observer pattern integration is ready. The system now has a professional, user-friendly interface with real-time updates.
